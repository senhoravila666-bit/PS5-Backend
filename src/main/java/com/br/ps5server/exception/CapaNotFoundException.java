package com.br.ps5server.exception;

public class CapaNotFoundException extends RuntimeException {

    public CapaNotFoundException(String id) {
        super("Capa não encontrada para o jogo id: " + id);
    }
}
