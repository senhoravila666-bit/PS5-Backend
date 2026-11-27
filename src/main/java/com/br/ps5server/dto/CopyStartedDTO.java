package com.br.ps5server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyStartedDTO {

    private String jobId;
    private String origem;
    private String destino;
}
