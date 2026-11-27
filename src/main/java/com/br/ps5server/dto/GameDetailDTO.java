package com.br.ps5server.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GameDetailDTO {
    private String id;
    private String descricao;
    private String imagem;
    private String imagemUrl;
    private String caminho;
    private boolean acessivel;
    private Long tamanhoBytes;
    private String plataforma;
    private String tipoArquivo;
    private String versao;
}