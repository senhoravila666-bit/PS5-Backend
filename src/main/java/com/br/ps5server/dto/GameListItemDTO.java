package com.br.ps5server.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GameListItemDTO {
    private String id;
    private String descricao;
    private String imagemUrl;
    private String url;
    private String plataforma;
    private String tipoArquivo;
    private String versao;
    private Long tamanhoBytes;
    private boolean acessivel;
}