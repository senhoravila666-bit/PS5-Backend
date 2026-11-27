package com.br.ps5server.service;

import com.br.ps5server.dto.*;

import java.nio.file.Path;
import java.util.List;

public interface GameService {

    GameListItemDTO criar(CreateGameRequest request);

    List<GameListItemDTO> listarTodos();

    GameDetailDTO buscarDetalhe(String id);

    GameDetailDTO atualizarDescricao(String id, String novaDescricao);

    /** Atualiza descrição, imagem (nome do arquivo de capa) e caminho em disco do jogo. */
    GameDetailDTO atualizarJogo(String id, UpdateGameRequest request);

    void excluir(String id);

    /** Inicia a cópia em background e retorna o jobId para consulta de progresso. */
    CopyStartedDTO iniciarCopia(String id, CopyRequest request);

    /** Consulta o progresso de uma cópia em andamento (ou já finalizada). */
    CopyStatusDTO buscarStatusCopia(String jobId);

    /** Lista todas as cópias conhecidas (de qualquer jogo), mais recente primeiro. */
    List<CopyStatusDTO> listarCopias();

    /** Remove do histórico as cópias já finalizadas (concluídas, com erro ou canceladas). */
    int limparCopiasFinalizadas();

    void pausarCopia(String jobId);

    void retomarCopia(String jobId);

    void cancelarCopia(String jobId);

    /** Resolve o caminho completo do arquivo de capa do jogo, validando que existe em disco. */
    Path buscarCaminhoCapa(String id);
}
