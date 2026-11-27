package com.br.ps5server.service.impl;

import com.br.ps5server.service.DiretorioService;

import com.br.ps5server.dto.DiretorioDTO;
import com.br.ps5server.dto.SubDiretorioDTO;
import com.br.ps5server.exception.DiretorioInvalidoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class DiretorioServiceImpl implements DiretorioService {

    /** Extensões de arquivo reconhecidas como "jogo" na navegação. */
    private static final Set<String> EXTENSOES_ARQUIVO_JOGO = Set.of(".rar", ".zip", ".7z", ".iso", ".pkg");

    @Override
    public DiretorioDTO listarRaizes() {
        log.info("Listando unidades de disco disponíveis no sistema");
        File[] raizes = File.listRoots();

        List<SubDiretorioDTO> subDiretorios = raizes == null
                ? List.of()
                : Arrays.stream(raizes)
                .map(f -> SubDiretorioDTO.builder()
                        .nome(f.getPath())
                        .caminho(f.getPath())
                        .tipo("PASTA")
                        .build())
                .toList();

        log.debug("Unidades encontradas: {}", subDiretorios.size());

        return DiretorioDTO.builder()
                .caminhoAtual(null)
                .caminhoPai(null)
                .subDiretorios(subDiretorios)
                .build();
    }

    @Override
    public DiretorioDTO listarSubdiretorios(String caminhoStr) {
        log.info("Listando conteúdo de: {}", caminhoStr);
        Path caminho = Paths.get(caminhoStr);

        if (!Files.exists(caminho) || !Files.isDirectory(caminho)) {
            log.warn("Diretório inválido solicitado: {}", caminhoStr);
            throw new DiretorioInvalidoException(caminhoStr);
        }

        File[] entradas = caminho.toFile().listFiles();
        List<SubDiretorioDTO> itens = entradas == null
                ? List.of() // sem permissão de leitura — segue com lista vazia
                : Arrays.stream(entradas)
                .filter(f -> f.isDirectory() || temExtensaoDeJogo(f.getName()))
                .sorted(Comparator
                        .comparing((File f) -> !f.isDirectory()) // pastas primeiro, depois arquivos
                        .thenComparing(File::getName, String.CASE_INSENSITIVE_ORDER))
                .map(f -> SubDiretorioDTO.builder()
                        .nome(f.getName())
                        .caminho(f.getAbsolutePath())
                        .tipo(f.isDirectory() ? "PASTA" : "ARQUIVO")
                        .build())
                .toList();

        Path pai = caminho.getParent();
        log.debug("Itens encontrados em {}: {}", caminhoStr, itens.size());

        return DiretorioDTO.builder()
                .caminhoAtual(caminho.toString())
                .caminhoPai(pai != null ? pai.toString() : null)
                .subDiretorios(itens)
                .build();
    }

    private boolean temExtensaoDeJogo(String nomeArquivo) {
        String nomeLower = nomeArquivo.toLowerCase();
        return EXTENSOES_ARQUIVO_JOGO.stream().anyMatch(nomeLower::endsWith);
    }
}
