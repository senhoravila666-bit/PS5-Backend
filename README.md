# PS5 Library Backend

Backend Java 21 + Spring Boot + MongoDB + Lombok, padrão MVC, para o catálogo
de jogos de PS5. O Mongo guarda a capa/descrição/caminho de cada jogo; o
backend acessa o disco (D:, E:, F:, G:, H:, I:) apenas para validar o caminho
e executar a cópia.

## Estrutura (MVC)

```
src/main/java/com/br/ps5server/
  Ps5ServerApplication.java   -> classe principal
  config/WebConfig.java         -> CORS para o front React
  controller/GameController.java
  service/GameService.java              (interface)
  service/impl/GameServiceImpl.java     (implementação, com logs)
  repository/GameRepository.java        (Mongo)
  model/Game.java                       (@Document)
  dto/                                   (objetos de entrada/saída da API)
  exception/                             (exceções + handler global)
src/main/resources/application.yml
```

## Pré-requisitos

- Java 21
- Maven (o IntelliJ já resolve isso sozinho ao abrir o `pom.xml`)
- MongoDB rodando local na porta padrão (`mongodb://localhost:27017`)

## Como rodar no IntelliJ

1. `File > Open` e selecione a pasta `ps5-server` (o `pom.xml` na raiz).
2. Deixe o Maven baixar as dependências.
3. Rode `Ps5ServerApplication.java` (botão play na classe principal).
4. A API sobe em `http://localhost:8080`.

Se o Lombok não estiver gerando os getters/setters no IntelliJ, instale o
plugin **Lombok** (Settings > Plugins) e habilite **Annotation Processing**
em Settings > Build, Execution, Deployment > Compiler > Annotation Processors.

## Banco de dados (Mongo)

Coleção: `games`, banco: `ps5library` (definido em `application.yml`).

Documento de exemplo pra testar (insira via `mongosh` ou Compass):

```json
{
  "descricao": "Spider-Man 2",
  "imagem": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAAB...",
  "url": "D:\\Games\\Spider-Man 2"
}
```

```js
use ps5library
db.games.insertOne({
  descricao: "Spider-Man 2",
  imagem: "data:image/png;base64,...",
  url: "D:\\Games\\Spider-Man 2"
})
```

## Endpoints

| Método | Rota                          | Descrição                                                        |
|--------|-------------------------------|-------------------------------------------------------------------|
| GET    | `/api/jogos`                  | Lista o catálogo: `id`, `descricao`, `imagem`, `url`               |
| GET    | `/api/jogos/{id}`             | Detalhe: `descricao`, `caminho`, `acessivel`, `tamanhoBytes`       |
| PUT    | `/api/jogos/{id}/descricao`   | Edita a descrição — body: `{ "descricao": "novo nome" }`           |
| POST   | `/api/jogos/{id}/copiar`      | Copia a pasta de origem — body: `{ "destino": "E:\\Backup" }`      |
| DELETE | `/api/jogos/{id}`             | Remove o registro do catálogo (Mongo). Não apaga os arquivos.     |

### Exemplo de resposta — `GET /api/jogos`

```json
[
  {
    "id": "665f1a2b3c4d5e6f7a8b9c0d",
    "descricao": "Spider-Man 2",
    "imagem": "data:image/png;base64,...",
    "url": "D:\\Games\\Spider-Man 2"
  }
]
```

### Exemplo de resposta — `GET /api/jogos/{id}`

```json
{
  "id": "665f1a2b3c4d5e6f7a8b9c0d",
  "descricao": "Spider-Man 2",
  "caminho": "D:\\Games\\Spider-Man 2",
  "acessivel": true,
  "tamanhoBytes": 52843212800
}
```

### Exemplo de resposta — `POST /api/jogos/{id}/copiar`

```json
{
  "origem": "D:\\Games\\Spider-Man 2",
  "destino": "E:\\Backup\\Spider-Man 2",
  "sucesso": true,
  "mensagem": "Cópia concluída com sucesso"
}
```

## Erros

Tratados globalmente em `GlobalExceptionHandler`, sempre no formato:

```json
{
  "timestamp": "2026-08-01T12:34:56Z",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Jogo não encontrado para o id: 123"
}
```

- `404` — jogo não encontrado (`GameNotFoundException`)
- `400` — corpo da requisição inválido (ex: descrição ou destino vazio)
- `500` — erro ao copiar (origem não existe, sem permissão, disco cheio, etc)

## Logs

Todo fluxo de cada endpoint é logado (`@Slf4j`) em `GameController` e
`GameServiceImpl`: requisição recebida, ação realizada (listar, buscar, editar,
copiar, excluir) e qualquer erro com stacktrace. Padrão configurado em
`application.yml` (`logging.pattern.console`), nível `DEBUG` para o pacote
`com.br.ps5server` e `INFO` para o restante.

## Decisões tomadas (avise se quiser mudar)

- `DELETE` remove só o registro do Mongo — não apaga a pasta física do jogo.
  Se quiser que também apague em disco, é só pedir que eu ajusto o service.
- Cópia usa `FileSystemUtils.copyRecursively` (já vem no Spring, sem lib extra)
  — funciona tanto para pasta quanto para arquivo único.
- `imagem` é tratada como uma string livre (o que você já tiver cadastrado no
  Mongo — base64 ou caminho); o backend não faz nenhum processamento nela.
