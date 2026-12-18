# Nota arquitetural — IscteCraft

Decisões de desenho do projeto e as suas contrapartidas. Os diagramas de classes estão em `docs/uml/`: `uml_final.puml` é o diagrama completo e há duas vistas mais legíveis (`uml_final_1_personagens` e `uml_final_2_itens_sistemas`).

## 1. Duas camadas: jogo e motor

A regra principal foi **a camada de jogo não conhece o motor**. Os pacotes `gameobject`, `acoes`, `crafting`, `inventory`, `loot`, `persistence` e `shop` não importam nada de `com.jme3`. Isso confirma-se com `grep`. Por isso cada sistema se testa com um `main` simples (as classes `*Demo`), sem abrir a janela do jogo.

O motor (`appstate`, `engine`, `voxel`, `hud`) desenha, lê o teclado e faz a física. A ligação entre as duas camadas faz-se sempre por **interfaces ou tipos neutros definidos na camada de jogo**, que o motor implementa ou lê:

| Ponte | O que resolve |
|---|---|
| `Updatable` + `GameLogicAppState` | o motor chama `update(tpf)` em todos os objetos e sistemas de jogo, uma vez por frame |
| `Terreno` (implementado por `TerrenoVoxel`) | os inimigos andam no relevo e sentem os blocos (areia abranda, barricada fere) sem saberem o que é um voxel |
| `Aparencia` (record) | cada inimigo diz como é (cores, tamanho) e o `RenderAppState` desenha-o |
| `TipoBloco` + `Colocavel` + `LocalDeConstrucao` | itens viram blocos e blocos viram itens; o motor só sabe pôr o bloco no sítio |
| `Danificavel` | o combate ataca "qualquer coisa que se possa ferir" sem conhecer os tipos de inimigo |
| Ouvintes (`OuvinteFases`, `OuvinteWaves`, `OuvinteMensagens`, `OuvinteFimDeJogo`) | o HUD reage ao jogo sem o jogo saber que há HUD |

**Contrapartida:** o enunciado pedia para não alterar o motor, mas os mínimos obrigavam a isso: NPCs visíveis, colocar blocos, teclas novas, efeitos dos blocos. As alterações ficaram em AppStates novos (`CombateAppState`, `GameLogicAppState`, `CicloDiaNoiteAppState`, `HudAppState`). Quando foi preciso mexer em código do motor, isso ficou explicado no PR respetivo, por exemplo a correção de `VoxelWorld.getBlock` para coordenadas fora do mundo.

## 2. Hierarquias: herança só onde há "é um"

- `GameObject → Character → {Player, AllyNpc, Inimigo}` e `Inimigo → {Zombie, Aranha, Boss → Brutamontes, RainhaAranha, SenhorDaFloresta}`.
- `GameObject → Item → MeleeWeapon → {WoodenSword, StoneAxe, HunterSpear, ReinforcedSword}`, mais os materiais e consumíveis.
- Capacidades transversais são **interfaces**, não classes base: `Stackable`, `Colocavel` (que estende `Stackable`), `Interactable`, `Danificavel`, `Updatable`. Uma `WoodItem` é um `Item`, empilha-se e coloca-se; uma espada não empilha.
- Quando a relação é "tem um", usou-se **composição**: o `Player` tem um `Inventory`, o `VendorNpc` tem uma `Shop`, uma `Wave` tem uma `Dificuldade`, o `CraftingManager` tem as `Recipe`.

## 3. Padrões usados (e porquê)

- **Template method.** `Inimigo.update` e `AllyNpc.update` são `final`: tratam do que é comum (tempos, morte, efeitos do chão) e chamam o método abstrato `atualizarIA`/`updateAI`, que cada subclasse implementa. Garante que nenhum inimigo se esquece das regras comuns.
- **Máquina de estados.** Cada inimigo está num `EstadoInimigo` (parado, perseguir, atacar, recuar, preparar, investida, invocar, descansar). Cada subclasse decide as transições num `switch`. *Contrapartida:* um enum partilhado é simples de ler e de mostrar no motor (o render pisca conforme o estado), mas obriga cada inimigo a ignorar os estados que não usa (`default`). O padrão State, com uma classe por estado, isolava melhor, mas eram ~15 classes pequenas para o mesmo comportamento.
- **Observer.** Fases, waves, mensagens e fim de jogo avisam listas de ouvintes. O `GestorWaves` ouve as fases, o `GestorFimDeJogo` ouve as waves e o HUD ouve tudo. Assim se juntam sistemas sem os acoplar.
- **Fábricas.** `FabricaInimigos` (ex.: `Aranha::new`) permite à Rainha Aranha invocar aranhas sem saber construí-las. `Recipe` e `ShopOffer` guardam um `Supplier<Item>` e `LootEntry` uma `IntFunction<Item>` para criar o item. `TipoBloco.criarItem` cria o item de cada bloco.
- **Estratégia (simples).** O `PlanoWaves` decide que inimigos e que boss aparecem em cada wave. Para mudar a mistura não é preciso mexer no `GestorWaves`.

## 4. Erros

Cada subsistema tem a sua hierarquia de **exceções verificadas**, para quem chama ser obrigado a tratar o erro:

- `InventoryException` → cheio / item inexistente;
- `CraftingException` → receita inválida / recursos insuficientes;
- `ShopException` → points insuficientes / artigo inexistente;
- `SaveException` → save corrompido.

Erros de programação (argumentos null, valores negativos) são `IllegalArgumentException`. As operações compostas validam tudo antes de mudar o estado, por exemplo o crafting e a compra. Assim um erro a meio não deixa o inventário meio alterado.

## 5. Persistência e geração

- **Save** em texto `chave=valor`, legível e fácil de depurar; os itens ficam como `Tipo:valor`.
- **Highscore** num ficheiro à parte. A `TabelaHighscores` guarda o top-N numa `PriorityQueue` invertida: a cabeça é o pior resultado, por isso manter só os N melhores é um `poll()`.
- **Geração determinística.** Todas as decisões aleatórias vêm da seed: grelhas de *value noise* para relevo, clima e floresta, e um `Random` por célula de árvores. A seed fica no save. Os parâmetros estão em `docs/GERACAO.md`.

## 6. Limitações conhecidas

- O `RenderAppState` decide a forma de cada objeto com `instanceof` (código do motor original). Os inimigos já usam a `Aparencia`; os outros objetos ainda não.
- Os inimigos não têm *pathfinding*: andam em linha reta, sobem degraus de 1 bloco e deslizam ao longo das paredes. Uma parede de 2 blocos obriga-os a contornar, o que é desejável para as defesas, mas podem ficar presos em cantos.
- A física da água e da areia percorre a zona do terreno a intervalos fixos. Seria mais eficiente atualizar só à volta dos blocos que mudaram.
- O highscore usa um nome fixo ("Jogador"); não há ecrã para escrever o nome.
