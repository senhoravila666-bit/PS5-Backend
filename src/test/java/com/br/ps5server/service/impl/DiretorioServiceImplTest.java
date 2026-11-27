package com.br.ps5server.service.impl;

import com.br.ps5server.dto.SubDiretorioDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class DiretorioServiceImplTest {

    @TempDir
    Path diretorio;

    @Test
    void listaArquivosPkgEFormatosExistentes() throws Exception {
        Files.createDirectory(diretorio.resolve("pasta"));
        for (String nome : new String[]{"jogo.pkg", "outro.PKG", "jogo.rar", "jogo.zip", "jogo.7z", "jogo.iso", "ignorado.txt"}) {
            Files.createFile(diretorio.resolve(nome));
        }

        var itens = new DiretorioServiceImpl().listarSubdiretorios(diretorio.toString()).getSubDiretorios();

        assertThat(itens).extracting(SubDiretorioDTO::getNome)
                .containsExactly("pasta", "jogo.7z", "jogo.iso", "jogo.pkg", "jogo.rar", "jogo.zip", "outro.PKG");
        assertThat(itens).filteredOn(item -> item.getNome().endsWith(".pkg") || item.getNome().endsWith(".PKG"))
                .extracting(SubDiretorioDTO::getTipo).containsOnly("ARQUIVO");
    }
}