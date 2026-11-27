package com.br.ps5server.controller;

import com.br.ps5server.dto.CopyStatusDTO;
import com.br.ps5server.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Consulta de progresso de jobs de cópia iniciados via POST /api/jogos/{id}/copiar. */
@Slf4j
@RestController
@RequestMapping("/api/copias")
@RequiredArgsConstructor
public class CopyController {

    private final GameService gameService;

    /** Lista todas as cópias conhecidas (de qualquer jogo), mais recente primeiro. */
    @GetMapping
    public ResponseEntity<List<CopyStatusDTO>> listar() {
        log.info("Requisição recebida: GET /api/copias");
        return ResponseEntity.ok(gameService.listarCopias());
    }

    /** Remove do histórico as cópias já concluídas, com erro ou canceladas. */
    @DeleteMapping("/finalizadas")
    public ResponseEntity<Map<String, Integer>> limparFinalizadas() {
        log.info("Requisição recebida: DELETE /api/copias/finalizadas");
        int removidos = gameService.limparCopiasFinalizadas();
        return ResponseEntity.ok(Map.of("removidos", removidos));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<CopyStatusDTO> buscarStatus(@PathVariable String jobId) {
        log.info("Requisição recebida: GET /api/copias/{}", jobId);
        return ResponseEntity.ok(gameService.buscarStatusCopia(jobId));
    }

    @PostMapping("/{jobId}/pausar")
    public ResponseEntity<Void> pausar(@PathVariable String jobId) {
        log.info("Requisição recebida: POST /api/copias/{}/pausar", jobId);
        gameService.pausarCopia(jobId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{jobId}/retomar")
    public ResponseEntity<Void> retomar(@PathVariable String jobId) {
        log.info("Requisição recebida: POST /api/copias/{}/retomar", jobId);
        gameService.retomarCopia(jobId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{jobId}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable String jobId) {
        log.info("Requisição recebida: POST /api/copias/{}/cancelar", jobId);
        gameService.cancelarCopia(jobId);
        return ResponseEntity.noContent().build();
    }
}
