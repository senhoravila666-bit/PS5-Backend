package com.br.ps5server.controller;

import com.br.ps5server.dto.DiretorioDTO;
import com.br.ps5server.service.DiretorioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Permite ao frontend navegar pelas pastas do disco (sem o navegador
 * precisar de acesso direto ao sistema de arquivos) para escolher o
 * destino de uma cópia.
 */
@Slf4j
@RestController
@RequestMapping("/api/diretorios")
@RequiredArgsConstructor
public class DiretorioController {

    private final DiretorioService diretorioService;

    /**
     * Sem 'caminho': lista as unidades disponíveis (D:, E:, F:, ...).
     * Com 'caminho': lista as subpastas daquele diretório.
     */
    @GetMapping
    public ResponseEntity<DiretorioDTO> listar(@RequestParam(required = false) String caminho) {
        log.info("Requisição recebida: GET /api/diretorios?caminho={}", caminho);
        if (caminho == null || caminho.isBlank()) {
            return ResponseEntity.ok(diretorioService.listarRaizes());
        }
        return ResponseEntity.ok(diretorioService.listarSubdiretorios(caminho));
    }
}
