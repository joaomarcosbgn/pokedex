# Pokédex Java

Projeto Java 21 com interface Swing, consumo da PokéAPI via HttpClient e leitura de JSON com Gson.

## Abrir

Abra a pasta `PokedexJava` no VS Code (File > Open Folder). Aguarde o Java carregar o `pom.xml` e baixar a dependência Gson. Execute `src/main/java/pokedex/App.java` usando **Run**.

Se o VS Code pedir para importar o projeto Maven, aceite. A conexão à internet é necessária para baixar o Gson e consultar os Pokémon.

## Estrutura

- `App.java`: inicia a interface.
- `PokedexGUI.java`: janela e busca sem travar a interface.
- `Pokemon.java`: modelo dos dados.
- `PokemonAPI.java`: chamada HTTP e leitura do JSON.
- `pom.xml`: configura Java 21 e Gson.

## Interface atualizada
Catálogo paginado, filtros, formas alternativas, classificação, imagens normal/shiny e detalhes de batalha. A taxa de captura não equivale à chance de encontro; os encontros são exibidos por jogo/local quando disponíveis. Requer internet. Filtros de geração/classificação podem demorar na primeira consulta; os resultados são armazenados em memória. Execute App.java no VS Code com Java 21 e dependências Maven resolvidas. Alternativamente: `mvn compile exec:java -Dexec.mainClass=pokedex.App`.
