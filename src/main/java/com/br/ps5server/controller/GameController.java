package com.br.ps5server.controller;

import com.br.ps5server.dto.*;
import com.br.ps5server.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/jogos")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    /** Insere um novo registro de jogo no catálogo (Mongo): descricao, imagem, url. */
    @PostMapping
    public ResponseEntity<GameListItemDTO> criar(@Valid @RequestBody CreateGameRequest request) {
        log.info("Requisição recebida: POST /api/jogos");
        GameListItemDTO criado = gameService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    /** Endpoint 1: lista o catálogo (id, descricao, imagemUrl, url) lido do Mongo. */
    @GetMapping
    public ResponseEntity<List<GameListItemDTO>> listar() {
        log.info("Requisição recebida: GET /api/jogos");
        return ResponseEntity.ok(gameService.listarTodos());
    }

    /** Endpoint 2: detalhe do jogo — descrição e caminho já validado em disco. */
    @GetMapping("/{id}")
    public ResponseEntity<GameDetailDTO> buscarDetalhe(@PathVariable String id) {
        log.info("Requisição recebida: GET /api/jogos/{}", id);
        return ResponseEntity.ok(gameService.buscarDetalhe(id));
    }

    /** Serve o arquivo de capa do jogo, lido da pasta centralizada configurada. */
    @GetMapping("/{id}/capa")
    public ResponseEntity<byte[]> buscarCapa(@PathVariable String id) throws IOException {
        log.info("Requisição recebida: GET /api/jogos/{}/capa", id);
        Path caminho = gameService.buscarCaminhoCapa(id);

        byte[] conteudo = Files.readAllBytes(caminho);
        String contentType = Files.probeContentType(caminho);
        MediaType mediaType = contentType != null ? MediaType.parseMediaType(contentType) : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok().contentType(mediaType).body(conteudo);
    }

    /** Edita a descrição do jogo cadastrado. */
    @PutMapping("/{id}/descricao")
    public ResponseEntity<GameDetailDTO> atualizarDescricao(
            @PathVariable String id,
            @Valid @RequestBody UpdateDescricaoRequest request) {
        log.info("Requisição recebida: PUT /api/jogos/{}/descricao", id);
        return ResponseEntity.ok(gameService.atualizarDescricao(id, request.getDescricao()));
    }

    /** Edita o jogo por completo: descrição, imagem (nome do arquivo de capa) e caminho em disco. */
    @PutMapping("/{id}")
    public ResponseEntity<GameDetailDTO> atualizar(
            @PathVariable String id,
            @Valid @RequestBody UpdateGameRequest request) {
        log.info("Requisição recebida: PUT /api/jogos/{}", id);
        return ResponseEntity.ok(gameService.atualizarJogo(id, request));
    }

    /**
     * Inicia a cópia da pasta do jogo (origem em disco) para o diretório de
     * destino informado. Roda em background — o progresso é consultado em
     * GET /api/copias/{jobId}.
     */
    @PostMapping("/{id}/copiar")
    public ResponseEntity<CopyStartedDTO> copiar(
            @PathVariable String id,
            @Valid @RequestBody CopyRequest request) {
        log.info("Requisição recebida: POST /api/jogos/{}/copiar", id);
        CopyStartedDTO iniciado = gameService.iniciarCopia(id, request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(iniciado);
    }

    /** Remove o registro do jogo do catálogo (Mongo). Não apaga os arquivos em disco. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable String id) {
        log.info("Requisição recebida: DELETE /api/jogos/{}", id);
        gameService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
