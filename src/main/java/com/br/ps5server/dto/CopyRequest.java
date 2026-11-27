package com.br.ps5server.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CopyRequest {

    @NotBlank(message = "O diretório de destino é obrigatório")
    private String destino;
}
