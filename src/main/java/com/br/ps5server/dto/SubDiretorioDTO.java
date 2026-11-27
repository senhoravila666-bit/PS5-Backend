package com.br.ps5server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubDiretorioDTO {
    private String nome;
    private String caminho;
    /** "PASTA" ou "ARQUIVO" — o front usa isso pra decidir entre navegar ou selecionar. */
    private String tipo;
}
