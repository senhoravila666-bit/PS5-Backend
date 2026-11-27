package com.br.ps5server.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GameNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(GameNotFoundException ex) {
        log.warn("Recurso não encontrado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildBody(ex.getMessage(), HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(CapaNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCapaNotFound(CapaNotFoundException ex) {
        log.warn("Capa não encontrada: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildBody(ex.getMessage(), HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(CopyJobNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCopyJobNotFound(CopyJobNotFoundException ex) {
        log.warn("Job de cópia não encontrado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildBody(ex.getMessage(), HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(DiretorioInvalidoException.class)
    public ResponseEntity<Map<String, Object>> handleDiretorioInvalido(DiretorioInvalidoException ex) {
        log.warn("Diretório inválido: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildBody(ex.getMessage(), HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(CopyJobStateException.class)
    public ResponseEntity<Map<String, Object>> handleCopyJobState(CopyJobStateException ex) {
        log.warn("Operação de cópia inválida para o estado atual: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(buildBody(ex.getMessage(), HttpStatus.CONFLICT));
    }

    @ExceptionHandler(GameCopyException.class)
    public ResponseEntity<Map<String, Object>> handleCopyError(GameCopyException ex) {
        log.error("Erro ao copiar arquivos do jogo: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildBody(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("Dados inválidos");
        log.warn("Falha de validação na requisição: {}", mensagem);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildBody(mensagem, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("Erro inesperado ao processar requisição", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildBody("Erro interno no servidor", HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private Map<String, Object> buildBody(String mensagem, HttpStatus status) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("erro", status.getReasonPhrase());
        body.put("mensagem", mensagem);
        return body;
    }
}
