package com.br.ps5server;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class Ps5ServerApplication {

    public static void main(String[] args) {
        log.info("Iniciando aplicação Ps5Server...");
        SpringApplication.run(Ps5ServerApplication.class, args);
        log.info("Aplicação Ps5Server iniciada com sucesso na porta configurada.");
    }
}
