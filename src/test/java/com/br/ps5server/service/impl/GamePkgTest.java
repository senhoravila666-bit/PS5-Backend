package com.br.ps5server.service.impl;

import com.br.ps5server.config.Ps5ServerProperties;
import com.br.ps5server.dto.CopyRequest;
import com.br.ps5server.dto.CreateGameRequest;
import com.br.ps5server.dto.UpdateGameRequest;
import com.br.ps5server.model.Game;
import com.br.ps5server.repository.GameRepository;
import com.br.ps5server.service.CopyJobManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GamePkgTest {

    @TempDir
    Path diretorio;

    @Test
    void cadastraEditaECopiaArquivoPkg() throws Exception {
        Path arquivo = Files.writeString(diretorio.resolve("jogo.pkg"), "conteudo do jogo");
        GameRepository repository = mock(GameRepository.class);
        when(repository.save(any(Game.class))).thenAnswer(invocation -> {
            Game game = invocation.getArgument(0);
            game.setId("1");
            return game;
        });
        CopyJobManager manager = new CopyJobManager();
        try {
            GameServiceImpl service = new GameServiceImpl(repository, new Ps5ServerProperties(), manager);
            CreateGameRequest cadastro = new CreateGameRequest();
            cadastro.setDescricao("Jogo");
            cadastro.setUrl(arquivo.toString());
            cadastro.setPlataforma("PS5");
            cadastro.setTipoArquivo("PKG");
            var criado = service.criar(cadastro);
            assertThat(criado.getUrl()).isEqualTo(arquivo.toString());
            assertThat(criado.getTipoArquivo()).isEqualTo("PKG");

            Game game = Game.builder().id("1").build();
            when(repository.findById("1")).thenReturn(Optional.of(game));
            UpdateGameRequest edicao = new UpdateGameRequest();
            edicao.setDescricao("Jogo editado");
            edicao.setUrl(arquivo.toString());
            edicao.setPlataforma("PS5");
            edicao.setTipoArquivo("PKG");
            var atualizado = service.atualizarJogo("1", edicao);
            assertThat(atualizado.getCaminho()).isEqualTo(arquivo.toString());
            assertThat(atualizado.getTipoArquivo()).isEqualTo("PKG");

            CopyRequest copia = new CopyRequest();
            Path destino = diretorio.resolve("destino");
            copia.setDestino(destino.toString());
            var job = service.iniciarCopia("1", copia);
            await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                    assertThat(manager.buscarJob(job.getJobId()).getStatus()).isEqualTo("DONE"));
            assertThat(Files.readString(destino.resolve("jogo.pkg"))).isEqualTo("conteudo do jogo");
        } finally {
            manager.encerrar();
        }
    }
}