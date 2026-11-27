package com.br.ps5server.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Representa o estado de uma cópia em andamento (ou finalizada).
 * Os contadores usam AtomicLong/volatile pois são escritos pela thread de
 * cópia e lidos pelas requisições HTTP de polling — threads diferentes.
 */
@Getter
public class CopyJob {

    private final String id;
    private final String jogoId;
    private final String jogoDescricao;
    private final String origem;
    private final String destino;
    private final Instant inicio;

    private volatile long totalBytes;
    private final AtomicLong bytesCopiadosAtomic = new AtomicLong(0);
    private volatile String status; // RUNNING, PAUSED, DONE, ERROR, CANCELLED
    private volatile String erro;

    @Setter
    private volatile Instant fim;

    private volatile boolean pausaSolicitada = false;
    private volatile boolean cancelamentoSolicitado = false;

    public CopyJob(String id, String jogoId, String jogoDescricao, String origem, String destino) {
        this.id = id;
        this.jogoId = jogoId;
        this.jogoDescricao = jogoDescricao;
        this.origem = origem;
        this.destino = destino;
        this.inicio = Instant.now();
        this.status = "RUNNING";
    }

    public void setTotalBytes(long totalBytes) {
        this.totalBytes = totalBytes;
    }

    public void adicionarBytesCopiados(long bytes) {
        bytesCopiadosAtomic.addAndGet(bytes);
    }

    public long getBytesCopiados() {
        return bytesCopiadosAtomic.get();
    }

    public void marcarConcluido() {
        this.status = "DONE";
        this.fim = Instant.now();
    }

    public void marcarErro(String mensagem) {
        this.status = "ERROR";
        this.erro = mensagem;
        this.fim = Instant.now();
    }

    public void marcarCancelado() {
        this.status = "CANCELLED";
        this.fim = Instant.now();
    }

    public void solicitarPausa() {
        this.pausaSolicitada = true;
        this.status = "PAUSED";
    }

    public void solicitarRetomada() {
        this.pausaSolicitada = false;
        this.status = "RUNNING";
    }

    public void solicitarCancelamento() {
        this.cancelamentoSolicitado = true;
    }
}
