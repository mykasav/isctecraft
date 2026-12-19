# Nota Arquitetural — ISCTECraft

## 1. Visão Geral
O **ISCTECraft** é uma aplicação Java 17 desenvolvida com **jMonkeyEngine (jME 3.9.0)**, utilizando **Minie** para física e **Lemur** para interface gráfica. A arquitetura está organizada por *packages* dentro de `src/main/java/jogo`, separando os estados do motor gráfico (`appstate`, `engine`, `voxel`, `hud`) da lógica de domínio e sistemas de jogo (`gameobject`, `acoes`, `inventory`, `crafting`, `loot`, `shop`, `persistence`, `framework.math`, `util`).

## 2. Organização dos Packages (`src/main/java/jogo`)

* **`jogo`**: Contém a classe principal `Jogo`, responsável por arrancar a aplicação e registar os `AppState` do motor.
* **`jogo.appstate`**: Gere os diferentes estados do ciclo de vida do jMonkeyEngine:
    * `CicloDiaNoiteAppState` (iluminação e ciclo temporal)
    * `CombateAppState` (lógica de combate)
    * `GameLogicAppState` (regras e progressão do jogo)
    * `HudAppState` (ligação entre o estado do jogo e a interface gráfica)
    * `InputAppState` (entradas do teclado e rato)
    * `InteractionAppState` (interações do jogador com o mundo e entidades)
    * `PlayerAppState` (movimento e estado do jogador)
    * `RenderAppState` (gestão de renderização)
    * `WorldAppState` (integração do mundo voxel no motor)
* **`jogo.engine`**: Infraestrutura de apoio ao motor gráfico, contendo `GameRegistry` e `RenderIndex`.
* **`jogo.framework.math`**: Matemática independente do motor gráfico (`Vec3`).
* **`jogo.util`**: Utilitários partilhados, incluindo geração procedural de texturas (`ProcTextures`).
* **`jogo.gameobject`**: Entidades e domínio do jogo, centrado na classe base `GameObject` e organizado nos subpackages `character`, `ciclo`, `combate`, `item` e `wave`.
* **`jogo.voxel`**: Representação, geração e renderização do mundo voxel:
    * Estrutura e geração: `VoxelWorld`, `TerrenoVoxel`, `Chunk`, `GeradorTerreno` e `GeradorArvores`.
    * Blocos e geometria: `MeshBuilder`, `VoxelBlock`, `VoxelBlockType` e `VoxelPalette`.
    * Subpackage `jogo.voxel.blocks`: `AirBlockType`, `BarricadeBlockType`, `DirtBlockType`, `GrassBlockType`, `IceBlockType`, `LeavesBlockType`, `SandBlockType`, `StoneBlockType`, `WaterBlockType` e `WoodBlockType`.
* **`jogo.acoes`**: Coordenação das ações do jogador e comunicação de eventos:
    * `GestorAcoes`, `SistemaConstrucao` e `SistemaRecolha`.
    * Sistema de mensagens: `Mensageiro` e interface `OuvinteMensagens`.
    * Classes de demonstração: `AcoesDemo` e `ConstrucaoDemo`.
* **`jogo.hud`**: Componentes gráficos da interface do utilizador: `BarraHud`, `PainelHud`, `SlotHud`, `TextoHud`, `Desenho` e `Icones`.
* **`jogo.inventory`**: Gestão do inventário (`Inventory`, `InventoryDemo`) e exceções próprias (`InventoryException`, `InventoryFullException`, `ItemNotFoundException`).
* **`jogo.crafting`**: Sistema de receitas e criação de itens (`CraftingManager`, `Recipe`, `RecipeIngredient`, `CraftingShopDemo`) e exceções dedicadas (`CraftingException`, `InsufficientResourcesException`, `InvalidRecipeException`).
* **`jogo.loot`**: Sistema de recompensas aleatórias (`LootTable`, `LootEntry`, `LootResult`, `LootCraftingAllyDemo`) e enumeração `Rarity`.
* **`jogo.shop`**: Sistema de loja e trocas por pontos (`Shop`, `ShopOffer`) com exceções específicas (`ShopException`, `InsufficientPointsException`, `ShopItemNotFoundException`).
* **`jogo.persistence`**: Persistência de dados em ficheiros de texto:
    * Gravação e carregamento do estado de jogo: `SaveManager` e `SaveData`.
    * Tabela de pontuações máximas (*top-N*): `GestorHighscores`, `TabelaHighscores` e `EntradaHighscore`.

## 3. Decisões Arquiteturais
1. **Separação por `AppState`**: Cada responsabilidade do motor (mundo, jogador, combate, ciclo dia/noite, input, interação, HUD e renderização) está isolada no seu próprio `AppState`.
2. **Extensibilidade de blocos voxel**: Todos os tipos de bloco (`AirBlockType`, `DirtBlockType`, `StoneBlockType`, etc.) derivam de `VoxelBlockType` dentro de `jogo.voxel.blocks`, permitindo adicionar novos blocos sem alterar o núcleo do `VoxelWorld`.
3. **Tratamento de erros com exceções próprias**: Os módulos `inventory`, `crafting` e `shop` definem exceções específicas para erros previsíveis em vez de falhas silenciosas.
4. **Comunicação desacoplada**: O package `acoes` utiliza o par `Mensageiro` / `OuvinteMensagens` para notificar eventos sem acoplar diretamente os sistemas de jogo à interface.
5. **Persistência e testes independentes da interface**: As classes de `jogo.persistence` não dependem da janela gráfica do jMonkeyEngine, permitindo testar gravação, carregamento e highscores com **JUnit 5** (`SaveManagerTest` e `GestorHighscoresTest` em `src/test/java/jogo/persistence`) através de `.\gradlew.bat test`.