package com.br.ps5server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiretorioDTO {
    private String caminhoAtual;
    private String caminhoPai;
    private List<SubDiretorioDTO> subDiretorios;
}
