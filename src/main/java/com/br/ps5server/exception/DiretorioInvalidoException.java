package com.br.ps5server.exception;

public class DiretorioInvalidoException extends RuntimeException {

    public DiretorioInvalidoException(String caminho) {
        super("Diretório inválido ou inacessível: " + caminho);
    }
}
