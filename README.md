# IscteCraft — Projeto de POO 2026/27

Projeto de grupo da UC de Programação Orientada a Objetos (LDSA, turma DSA, Iscte Sintra).
Mini-jogo 3D em primeira pessoa, em Java, sobre o motor fornecido (jMonkeyEngine).

**Entrega final:** 20 de dezembro de 2026

## Correr o projeto

Requisitos: JDK 17 ou superior.

```bash
# Windows
gradlew.bat run
# macOS / Linux
./gradlew run
```

No IntelliJ: *File → Open* na pasta do projeto, escolher o JDK 17+ e correr a tarefa Gradle `run`.

### Controlos

| Tecla | Ação |
|---|---|
| `WASD` · `Espaço` · `Shift` | mover · saltar · correr |
| `Tab` | captura / liberta o rato |
| clique esquerdo | ataca o inimigo na mira, ou parte o bloco (larga o material) |
| `E` | interage com um objeto/NPC; apontado a um bloco, coloca o bloco escolhido |
| `Q` | escolhe que bloco colocar (madeira, pedra, areia, barricada) |
| `H` | bebe uma poção de vida do inventário |
| `C` · `B` · `F` | escolhe a receita · escolhe o artigo da loja (perto do vendedor) · fabrica/compra |
| `N` | começa a noite já |
| `K` · `P` | guarda · carrega o jogo |
| `R` | volta ao spawn; no ecrã de fim de jogo, joga outra vez |
| `L` · `F5` | modo de render · estatísticas do motor |
| `Esc` | sai |

### O jogo

De dia recolhes materiais, fabricas armas e defesas e constróis à volta do acampamento. À noite sobrevives a uma wave de inimigos (zombies e aranhas), com um boss nas waves 5, 10, 15 e 20. Derrotar o boss final da wave 25 é a vitória. Se morres, o jogo acaba. Em ambos os casos o resultado fica no highscore (`saves/highscores.txt`).

Mais detalhes em `docs/CONCEITO.md` (jogo, inimigos e bosses), `docs/GERACAO.md` (mundo e blocos) e `docs/FORMATO_SAVE.md` (save e highscore).

### Testes

Cada sistema tem uma classe `*Demo` com um `main` que testa os contratos e os casos de erro (OK/FALHOU), sem o motor. Exemplos: `InimigosDemo`, `ConstrucaoDemo`, `FimDeJogoDemo`, `HighscoreDemo`, `SaveDemo`, `InventoryDemo`, `CraftingShopDemo`, `LootCraftingAllyDemo`, `AcoesDemo`.

## Estrutura

| Pasta | O que é | Quem mexe |
|---|---|---|
| `src/main/java/jogo/gameobject/`, `acoes/`, `crafting/`, `inventory/`, `loot/`, `persistence/`, `shop/` | Camada de jogo, **sem imports `com.jme3`** | Grupo |
| `src/main/java/jogo/appstate/`, `engine/`, `voxel/` | Motor fornecido | Só quando necessário, e sempre com nota no PR |
| `docs/` | Documentação do motor, UML, nota arquitetural, registo de IA | Grupo |

## Regras de trabalho (Git)

1. Ninguém faz push direto para `main`.
2. Cada tarefa tem uma branch: `feature/<nome-curto>`, `docs/<nome>` ou `fix/<nome>`.
3. Abre-se um Pull Request e outra pessoa do grupo revê antes do merge.
4. Antes de abrir o PR, o projeto tem de compilar (`./gradlew compileJava`).
5. Commits pequenos, com mensagens claras em português (ex.: `Adiciona bloco de areia com queda`).

## Registo de uso de IA

Todo o uso de IA fica registado em `docs/REGISTO_IA.md` (obrigatório pelo enunciado).
Código feito com ajuda de IA tem de ser percebido e defendido por quem o submete.

## Grupo

| Nome | Número |
|---|---|
| Mykhaylo Savchyshkin | 139718 | 
| | |
| | |
| | |
