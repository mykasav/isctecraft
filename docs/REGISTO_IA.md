
# Registo de Uso de IA

Segue o formato pedido em `docs/PROJECT_PT.md` (Política de Uso de IA) e o
"Guia para uma Utilização Responsável da Inteligência Artificial em Trabalhos Académicos" do ISCTE.

| # | Data | Autor | Ferramenta | Contexto | Prompt (exato) | Output relevante | Decisão (usar / alterar / rejeitar) | Reflexão | Commit |
|---|---|---|---|---|---|---|---|---|---|
| 1 | 2026-11-14 | Mykhaylo | Claude | Análise do enunciado e do motor; preparação do repositório e planeamento de tarefas | (copiar da conversa) | Resumo do enunciado, análise do motor, README e estrutura do repo | | | |
| 2 | 2026-11-21 | Mykhaylo | Claude | Ciclo de update dos objetos de jogo e rendering de NPCs (semana 1) | "eu agora queria fazer o meu codigo , podes explicar oque consiste essa tarefa?" / "vamos fazer um npc de teste" / "o npc spawnou longe de mim , como o faco spawnar ao meu lado" | Interface `Updatable`, `GameLogicAppState`, ramo `Character` no `RenderAppState`, `NpcTeste`, criação do NPC no 1.º frame (`Jogo.simpleUpdate`) | Usar (colado e testado passo a passo) | | PR #3 |
| 3 | 2026-11-21 | Mykhaylo | Claude | Revisão do PR #2 (blocos relva/terra do João) para cumprir as regras do enunciado | "poderias corrigir o pr do joao para que seja \"legal\" , que va de encontro com as instrucoes da professora" | Repor Javadoc/getters do motor, `hasRandomizedUV()` em vez de `DIRT_ID` no `Chunk`, `getMaterial(am, face, blockPos)`, Javadoc nos blocos | Usar | | f00b0e0 |
| 4 | 2026-11-21 | Mykhaylo | Claude | Resolver o conflito entre o PR #3 e a `main` no `VoxelWorld.generateLayers` | "podes rever o repo e resolver os conflitos" | Plano 50×50 de teste mantido, agora com blocos de relva (`GRASS_ID`) | Usar | | PR #3 |
| 5 | 2026-11-22 | Miguel | Antigravity | Implementação das primeiras classes de itens (WoodItem, StoneItem, HealthPotion) com Javadoc, encapsulamento e onInteract | "Os entregaveis e as datas são as que estao no git, o primeiro ´que tenho de fazer é: 2–3 classes de itens simples com Javadoc" | Classes `WoodItem`, `StoneItem` e `HealthPotion` em `jogo.gameobject.item`, Javadoc na classe `Item`, e registo de instâncias de teste no `Jogo.java` | Usar | Aprendi como estender a classe abstrata `Item`, inicializar o construtor base com `super()`, proteger atributos com `private` e getters/setters, e sobrescrever `onInteract()` para interagir via tecla E. | 0d23397 |
| 6 | 2026-11-27 | João | ChatGPT (GPT-6) | Geração procedural de árvores e implementação dos blocos funcionais Areia, Gelo e Água; separação entre renderização e colisões; integração da física e propagação da água | Pedidos de orientação para criação de árvores, implementação da gravidade da areia, deslizamento no gelo e propagação limitada da água | Orientação e código para geração de árvores, `WaterBlockType`, `isVisible()`, separação das geometrias visuais e de colisão em `Chunk`, `updateWaterPhysics()` e integração dos comportamentos nos AppStates | Alterar e usar após revisão e testes | A IA ajudou a estruturar a geração procedural e os comportamentos dos blocos. O código foi integrado no projeto e deverá ser revisto e testado para garantir a compreensão das decisões de implementação. | A preencher |

## Observações

- A IA foi utilizada como ferramenta de apoio à aprendizagem, análise e resolução de problemas de programação.
- As sugestões de código foram analisadas e adaptadas à arquitetura existente do ISCTECraft.
- A compilação foi validada através de `.\gradlew.bat clean build`.
- Os prompts apresentados de forma resumida devem ser substituídos pelas transcrições literais caso a política do projeto exija a reprodução integral das conversas.
- O identificador do commit deve ser preenchido depois de as alterações serem submetidas ao Git.

