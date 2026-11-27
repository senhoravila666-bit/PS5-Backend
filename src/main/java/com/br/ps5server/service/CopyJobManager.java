package com.br.ps5server.service;

import com.br.ps5server.exception.CopyJobNotFoundException;
import com.br.ps5server.exception.CopyJobStateException;
import com.br.ps5server.model.CopyJob;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
public class CopyJobManager {

    private static final int TAMANHO_BUFFER = 1024 * 1024; // 1 MB
    private static final Set<String> STATUS_FINALIZADOS = Set.of("DONE", "ERROR", "CANCELLED");

    /** Sinal interno (não é uma falha real) usado só pra desenrolar a pilha ao cancelar. */
    private static class CancelamentoSolicitadoSignal extends RuntimeException {
        CancelamentoSolicitadoSignal() {
            super(null, null, false, false); // sem stacktrace, é só controle de fluxo
        }
    }

    private final Map<String, CopyJob> jobs = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public String iniciarCopia(Path origem, Path destino, String jogoId, String jogoDescricao) {
        String jobId = UUID.randomUUID().toString();
        CopyJob job = new CopyJob(jobId, jogoId, jogoDescricao, origem.toString(), destino.toString());
        jobs.put(jobId, job);

        log.info("Job de cópia criado. jobId={}, jogoId={}, origem={}, destino={}", jobId, jogoId, origem, destino);
        executor.submit(() -> executar(job, origem, destino));

        return jobId;
    }

    public CopyJob buscarJob(String jobId) {
        CopyJob job = jobs.get(jobId);
        if (job == null) {
            log.warn("Job de cópia não encontrado: {}", jobId);
            throw new CopyJobNotFoundException(jobId);
        }
        return job;
    }

    /** Todos os jobs conhecidos (em andamento ou já finalizados), mais recente primeiro. */
    public List<CopyJob> listarJobs() {
        return jobs.values().stream()
                .sorted(Comparator.comparing(CopyJob::getInicio).reversed())
                .toList();
    }

    /** Remove do histórico os jobs já finalizados (DONE/ERROR/CANCELLED). Retorna quantos foram removidos. */
    public int limparFinalizados() {
        List<String> paraRemover = jobs.entrySet().stream()
                .filter(e -> STATUS_FINALIZADOS.contains(e.getValue().getStatus()))
                .map(Map.Entry::getKey)
                .toList();

        paraRemover.forEach(jobs::remove);
        log.info("Removidos {} job(s) de cópia finalizados do histórico", paraRemover.size());
        return paraRemover.size();
    }

    public void pausar(String jobId) {
        CopyJob job = buscarJob(jobId);
        if (!"RUNNING".equals(job.getStatus())) {
            throw new CopyJobStateException(
                    "Só é possível pausar uma cópia em andamento (status atual: " + job.getStatus() + ")");
        }
        job.solicitarPausa();
        log.info("Pausa solicitada. jobId={}", jobId);
    }

    public void retomar(String jobId) {
        CopyJob job = buscarJob(jobId);
        if (!"PAUSED".equals(job.getStatus())) {
            throw new CopyJobStateException(
                    "Só é possível retomar uma cópia pausada (status atual: " + job.getStatus() + ")");
        }
        job.solicitarRetomada();
        log.info("Retomada solicitada. jobId={}", jobId);
    }

    public void cancelar(String jobId) {
        CopyJob job = buscarJob(jobId);
        if (STATUS_FINALIZADOS.contains(job.getStatus())) {
            throw new CopyJobStateException(
                    "Cópia já finalizada, não é possível cancelar (status atual: " + job.getStatus() + ")");
        }
        job.solicitarCancelamento();
        log.info("Cancelamento solicitado. jobId={}", jobId);
    }

    private void executar(CopyJob job, Path origem, Path destino) {
        try {
            log.info("Iniciando cópia. jobId={}", job.getId());

            long total = calcularTamanho(origem);
            job.setTotalBytes(total);
            log.debug("Tamanho total calculado. jobId={}, totalBytes={}", job.getId(), total);

            copiarRecursivo(origem, destino, job);

            job.marcarConcluido();
            log.info("Cópia concluída. jobId={}, totalBytes={}", job.getId(), total);

        } catch (CancelamentoSolicitadoSignal sinal) {
            log.info("Cópia cancelada pelo usuário. jobId={}. Removendo arquivos parciais em {}", job.getId(), destino);
            removerParcial(destino);
            job.marcarCancelado();

        } catch (IOException | RuntimeException e) {
            log.error("Erro ao executar cópia. jobId={}: {}", job.getId(), e.getMessage(), e);
            job.marcarErro(e.getMessage());
        }
    }

    private void copiarRecursivo(Path origem, Path destino, CopyJob job) throws IOException {
        if (Files.isRegularFile(origem)) {
            Files.createDirectories(destino.getParent());
            copiarArquivo(origem, destino, job);
            return;
        }

        Files.createDirectories(destino);
        try (var stream = Files.walk(origem)) {
            List<Path> arquivos = stream.filter(Files::isRegularFile).toList();
            for (Path arquivo : arquivos) {
                verificarCancelamento(job);
                Path relativo = origem.relativize(arquivo);
                Path destinoArquivo = destino.resolve(relativo);
                Files.createDirectories(destinoArquivo.getParent());
                copiarArquivo(arquivo, destinoArquivo, job);
            }
        }
    }

    private void copiarArquivo(Path origem, Path destino, CopyJob job) throws IOException {
        byte[] buffer = new byte[TAMANHO_BUFFER];
        try (InputStream in = Files.newInputStream(origem);
             OutputStream out = Files.newOutputStream(destino)) {
            int lidos;
            while ((lidos = in.read(buffer)) != -1) {
                aguardarSeEstiverPausado(job);
                verificarCancelamento(job);
                out.write(buffer, 0, lidos);
                job.adicionarBytesCopiados(lidos);
            }
        }
    }

    /** Bloqueia a thread de cópia (em espera curta) enquanto o job estiver pausado. */
    private void aguardarSeEstiverPausado(CopyJob job) {
        while (job.isPausaSolicitada() && !job.isCancelamentoSolicitado()) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CancelamentoSolicitadoSignal();
            }
        }
    }

    private void verificarCancelamento(CopyJob job) {
        if (job.isCancelamentoSolicitado()) {
            throw new CancelamentoSolicitadoSignal();
        }
    }

    /** Remove o que já foi copiado pro destino quando a cópia é cancelada no meio do caminho. */
    private void removerParcial(Path destino) {
        try {
            if (!Files.exists(destino)) {
                return;
            }
            if (Files.isDirectory(destino)) {
                try (var stream = Files.walk(destino)) {
                    stream.sorted(Comparator.reverseOrder()) // arquivos antes das pastas que os contêm
                            .forEach(p -> {
                                try {
                                    Files.deleteIfExists(p);
                                } catch (IOException e) {
                                    log.warn("Não foi possível remover {}: {}", p, e.getMessage());
                                }
                            });
                }
            } else {
                Files.deleteIfExists(destino);
            }
            log.info("Arquivos parciais removidos em {}", destino);
        } catch (IOException e) {
            log.warn("Falha ao remover arquivos parciais em {}: {}", destino, e.getMessage());
        }
    }

    private long calcularTamanho(Path caminho) throws IOException {
        if (Files.isRegularFile(caminho)) {
            return Files.size(caminho);
        }
        try (var stream = Files.walk(caminho)) {
            return stream
                    .filter(Files::isRegularFile)
                    .mapToLong(p -> {
                        try {
                            return Files.size(p);
                        } catch (IOException e) {
                            return 0L;
                        }
                    })
                    .sum();
        }
    }

    @PreDestroy
    public void encerrar() {
        log.info("Encerrando o executor de cópias...");
        executor.shutdown();
    }

}
