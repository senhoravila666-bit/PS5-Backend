package com.br.ps5server.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateDescricaoRequest {

    @NotBlank(message = "A descrição não pode estar vazia")
    private String descricao;
}
