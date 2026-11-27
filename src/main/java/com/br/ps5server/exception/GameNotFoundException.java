package com.br.ps5server.exception;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String id) {
        super("Jogo não encontrado para o id: " + id);
    }
}
