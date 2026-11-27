package com.br.ps5server.service.impl;

import com.br.ps5server.config.Ps5ServerProperties;
import com.br.ps5server.dto.*;
import com.br.ps5server.exception.CapaNotFoundException;
import com.br.ps5server.exception.GameCopyException;
import com.br.ps5server.exception.GameNotFoundException;
import com.br.ps5server.model.CopyJob;
import com.br.ps5server.model.Game;
import com.br.ps5server.repository.GameRepository;
import com.br.ps5server.service.CopyJobManager;
import com.br.ps5server.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final Ps5ServerProperties properties;
    private final CopyJobManager copyJobManager;

    @Override
    public GameListItemDTO criar(CreateGameRequest request) {
        log.info("Cadastrando novo jogo no catálogo. descricao={}, url={}, plataforma={}, tipoArquivo={}",
                request.getDescricao(), request.getUrl(), request.getPlataforma(), request.getTipoArquivo());

        Game game = Game.builder()
                .descricao(request.getDescricao())
                .imagem(request.getImagem())
                .url(request.getUrl())
                .plataforma(request.getPlataforma())
                .tipoArquivo(request.getTipoArquivo())
                .versao(request.getVersao())
                .build();

        Game salvo = gameRepository.save(game);
        log.debug("Jogo cadastrado com sucesso. id={}", salvo.getId());

        return GameListItemDTO.builder()
                .id(salvo.getId())
                .descricao(salvo.getDescricao())
                .imagemUrl(montarImagemUrl(salvo))
                .url(salvo.getUrl())
                .plataforma(salvo.getPlataforma())
                .tipoArquivo(salvo.getTipoArquivo())
                .versao(salvo.getVersao())
                .build();
    }

    @Override
    public List<GameListItemDTO> listarTodos() {
        log.info("Listando todos os jogos cadastrados no catálogo (Mongo)");
        List<Game> jogos = gameRepository.findAll();
        log.debug("Total de jogos encontrados: {}", jogos.size());

        return jogos.stream()
                .map(g -> {
                    Path caminho = Paths.get(g.getUrl());
                    boolean acessivel = Files.exists(caminho);
                    Long tamanho = acessivel ? calcularTamanho(caminho) : null;

                    return GameListItemDTO.builder()
                            .id(g.getId())
                            .descricao(g.getDescricao())
                            .imagemUrl(montarImagemUrl(g))
                            .url(g.getUrl())
                            .plataforma(g.getPlataforma())
                            .tipoArquivo(g.getTipoArquivo())
                            .versao(g.getVersao())
                            .tamanhoBytes(tamanho)
                            .acessivel(acessivel)
                            .build();
                })
                .toList();
    }

    @Override
    public GameDetailDTO buscarDetalhe(String id) {
        log.info("Buscando detalhes do jogo id={}", id);
        Game game = buscarOuFalhar(id);

        Path caminho = Paths.get(game.getUrl());
        boolean acessivel = Files.exists(caminho);
        Long tamanho = acessivel ? calcularTamanho(caminho) : null;

        if (!acessivel) {
            log.warn("Caminho em disco não acessível para o jogo id={}: {}", id, game.getUrl());
        } else {
            log.debug("Caminho acessível. id={}, tamanhoBytes={}", id, tamanho);
        }

        return GameDetailDTO.builder()
                .id(game.getId())
                .descricao(game.getDescricao())
                .imagem(game.getImagem())
                .imagemUrl(montarImagemUrl(game))
                .caminho(game.getUrl())
                .acessivel(acessivel)
                .tamanhoBytes(tamanho)
                .plataforma(game.getPlataforma())
                .tipoArquivo(game.getTipoArquivo())
                .versao(game.getVersao())
                .build();
    }

    @Override
    public GameDetailDTO atualizarDescricao(String id, String novaDescricao) {
        log.info("Atualizando descrição do jogo id={}", id);
        Game game = buscarOuFalhar(id);
        game.setDescricao(novaDescricao);
        gameRepository.save(game);
        log.debug("Descrição atualizada com sucesso para o jogo id={}", id);
        return buscarDetalhe(id);
    }

    @Override
    public GameDetailDTO atualizarJogo(String id, UpdateGameRequest request) {
        log.info("Atualizando jogo id={}. descricao={}, url={}, plataforma={}, tipoArquivo={}",
                id, request.getDescricao(), request.getUrl(), request.getPlataforma(), request.getTipoArquivo());
        Game game = buscarOuFalhar(id);
        game.setDescricao(request.getDescricao());
        game.setImagem(request.getImagem());
        game.setUrl(request.getUrl());
        game.setPlataforma(request.getPlataforma());
        game.setTipoArquivo(request.getTipoArquivo());
        game.setVersao(request.getVersao());
        gameRepository.save(game);
        log.debug("Jogo atualizado com sucesso. id={}", id);
        return buscarDetalhe(id);
    }

    @Override
    public void excluir(String id) {
        log.info("Excluindo registro do jogo id={} do catálogo (Mongo)", id);
        Game game = buscarOuFalhar(id);
        gameRepository.delete(game);
        log.debug("Registro removido do Mongo. id={}. Arquivos em disco NÃO são apagados.", id);
    }

    @Override
    public CopyStartedDTO iniciarCopia(String id, CopyRequest request) {
        Game game = buscarOuFalhar(id);
        Path origem = Paths.get(game.getUrl());
        Path destinoBase = Paths.get(request.getDestino());
        Path destino = destinoBase.resolve(origem.getFileName());

        if (!Files.exists(origem)) {
            log.error("Caminho de origem não existe para o jogo id={}: {}", id, origem);
            throw new GameCopyException("Caminho de origem não encontrado: " + origem, null);
        }

        log.info("Solicitando início de cópia assíncrona. id={}, origem={}, destino={}", id, origem, destino);
        String jobId = copyJobManager.iniciarCopia(origem, destino, game.getId(), game.getDescricao());

        return CopyStartedDTO.builder()
                .jobId(jobId)
                .origem(origem.toString())
                .destino(destino.toString())
                .build();
    }

    @Override
    public CopyStatusDTO buscarStatusCopia(String jobId) {
        return construirStatusDTO(copyJobManager.buscarJob(jobId));
    }

    @Override
    public List<CopyStatusDTO> listarCopias() {
        log.info("Listando todos os jobs de cópia conhecidos");
        return copyJobManager.listarJobs().stream()
                .map(this::construirStatusDTO)
                .toList();
    }

    @Override
    public int limparCopiasFinalizadas() {
        log.info("Solicitando limpeza dos jobs de cópia finalizados");
        return copyJobManager.limparFinalizados();
    }

    private CopyStatusDTO construirStatusDTO(CopyJob job) {
        long total = job.getTotalBytes();
        long copiados = job.getBytesCopiados();
        int progresso = total > 0 ? (int) Math.min(100, (copiados * 100) / total) : 0;

        boolean emAndamento = "RUNNING".equals(job.getStatus());
        Instant referenciaFim = job.getFim() != null ? job.getFim() : Instant.now();
        double segundosDecorridos = Duration.between(job.getInicio(), referenciaFim).toMillis() / 1000.0;
        Double velocidade = emAndamento && segundosDecorridos > 0.5 ? copiados / segundosDecorridos : null;

        Long tempoRestante = null;
        if (emAndamento && velocidade != null && velocidade > 0 && total > copiados) {
            tempoRestante = Math.round((total - copiados) / velocidade);
        }

        return CopyStatusDTO.builder()
                .jobId(job.getId())
                .jogoId(job.getJogoId())
                .jogoDescricao(job.getJogoDescricao())
                .status(job.getStatus())
                .origem(job.getOrigem())
                .destino(job.getDestino())
                .totalBytes(total)
                .bytesCopiados(copiados)
                .progresso(progresso)
                .velocidadeBytesPorSegundo(velocidade)
                .tempoRestanteSegundos(tempoRestante)
                .mensagemErro(job.getErro())
                .build();
    }

    @Override
    public void pausarCopia(String jobId) {
        log.info("Solicitando pausa da cópia. jobId={}", jobId);
        copyJobManager.pausar(jobId);
    }

    @Override
    public void retomarCopia(String jobId) {
        log.info("Solicitando retomada da cópia. jobId={}", jobId);
        copyJobManager.retomar(jobId);
    }

    @Override
    public void cancelarCopia(String jobId) {
        log.info("Solicitando cancelamento da cópia. jobId={}", jobId);
        copyJobManager.cancelar(jobId);
    }

    @Override
    public Path buscarCaminhoCapa(String id) {
        log.info("Resolvendo capa do jogo id={}", id);
        Game game = buscarOuFalhar(id);

        if (game.getImagem() == null || game.getImagem().isBlank()) {
            log.warn("Jogo id={} não possui capa cadastrada", id);
            throw new CapaNotFoundException(id);
        }

        Path caminho = Paths.get(properties.getCapasDir()).resolve(game.getImagem());
        if (!Files.exists(caminho)) {
            log.warn("Arquivo de capa não encontrado em disco para o jogo id={}: {}", id, caminho);
            throw new CapaNotFoundException(id);
        }

        return caminho;
    }

    private Game buscarOuFalhar(String id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Jogo não encontrado para o id={}", id);
                    return new GameNotFoundException(id);
                });
    }

    /** Monta a URL relativa que serve a capa do jogo, ou null se ele não tiver uma cadastrada. */
    private String montarImagemUrl(Game game) {
        if (game.getImagem() == null || game.getImagem().isBlank()) {
            return null;
        }
        return "/api/jogos/" + game.getId() + "/capa";
    }

    /** Soma recursiva do tamanho em bytes (arquivo único ou pasta inteira). */
    private long calcularTamanho(Path caminho) {
        try {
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
                                log.warn("Não foi possível ler o tamanho de {}: {}", p, e.getMessage());
                                return 0L;
                            }
                        })
                        .sum();
            }
        } catch (IOException e) {
            log.warn("Não foi possível calcular o tamanho de {}: {}", caminho, e.getMessage());
            return 0L;
        }
    }
}