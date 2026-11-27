package com.br.ps5server.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ps5server")
public class Ps5ServerProperties {

    /**
     * Pasta centralizada onde ficam os arquivos de capa dos jogos.
     * O Mongo guarda só o nome do arquivo (ex: "spiderman2.jpg"); o caminho
     * completo é sempre montado a partir daqui.
     */
    private String capasDir;
}
