package com.br.ps5server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyStatusDTO {
    private String jobId;
    private String jogoId;
    private String jogoDescricao;
    private String status; // RUNNING, PAUSED, DONE, ERROR, CANCELLED
    private String origem;
    private String destino;
    private long totalBytes;
    private long bytesCopiados;
    private int progresso; // 0-100
    private Double velocidadeBytesPorSegundo;
    private Long tempoRestanteSegundos;
    private String mensagemErro;
}
