package com.br.ps5server.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateGameRequest {

    @NotBlank(message = "descricao é obrigatória")
    private String descricao;

    private String imagem;

    @NotBlank(message = "url é obrigatória")
    private String url;

    @NotBlank(message = "plataforma é obrigatória")
    private String plataforma;

    @NotBlank(message = "tipoArquivo é obrigatório")
    private String tipoArquivo;

    private String versao;
}