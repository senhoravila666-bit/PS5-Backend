package com.br.ps5server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyResponseDTO {
    private String origem;
    private String destino;
    private boolean sucesso;
    private String mensagem;
}
