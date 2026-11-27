package com.br.ps5server.exception;

public class CopyJobNotFoundException extends RuntimeException {

    public CopyJobNotFoundException(String jobId) {
        super("Job de cópia não encontrado: " + jobId);
    }
}
