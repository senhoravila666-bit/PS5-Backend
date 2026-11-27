package com.br.ps5server.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "games")
public class Game {

    @Id
    private String id;

    private String descricao;

    /** Nome do arquivo de capa (armazenado na pasta central de capas). */
    private String imagem;

    /** Caminho absoluto em disco (pasta ou arquivo). */
    private String url;

    /** "PS5" ou "PS4". */
    private String plataforma;

    /** Tipo de armazenamento do jogo: FOLDER, FPKG, LZ4 ou EXFAT. */
    private String tipoArquivo;

    private String versao;
}