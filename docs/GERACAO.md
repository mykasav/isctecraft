# Geração do mundo e tipos de bloco

## Seed

O mundo é gerado a partir de uma seed (`VoxelWorld.getSeed()` / `setSeed()`, por omissão **12345**).
A mesma seed dá sempre o mesmo mundo: relevo, lagos, gelo e árvores. A seed é guardada no save.

Nenhum passo da geração usa `Math.random()` nem o relógio:

- o relevo, o clima e a floresta vêm de grelhas de valores aleatórios sorteadas com `new Random(seed)`, sempre pela mesma ordem (`GeradorTerreno`);
- cada célula de árvores tem o seu próprio `Random`, criado a partir da seed e das coordenadas da célula (`GeradorArvores`). Assim o resultado não depende da ordem em que as células são visitadas.

## Passos da geração (v2)

`VoxelWorld.generateLayers()` gera uma zona de 128×128 no centro do mundo (320×32×320).

1. **Relevo.** Heightmap com *value noise*: uma grelha larga (colinas) e uma estreita (irregularidades), interpoladas de forma suave. Cada coluna tem o bloco do topo, 3 blocos de terra por baixo e pedra até ao fundo.
2. **Bloco do topo** conforme a altura:
   - **areia** no fundo dos lagos e nas praias (colunas até 1 bloco acima da água, com um lago a 3 blocos ou menos);
   - **pedra** nos picos;
   - **relva** no resto.
3. **Lagos.** As colunas abaixo do nível da água enchem-se de água até esse nível. Como todas as colunas abaixo do nível ficam cheias, a água só tem água ou chão à volta e não escorre.
4. **Gelo.** Uma segunda grelha de ruído dá o "frio" de cada sítio. Nas zonas frias, a camada de cima dos lagos é gelo.
5. **Árvores.** No máximo uma por célula de 8×8, só em cima de relva. A probabilidade de uma célula ter árvore vem de uma terceira grelha (densidade da floresta), o que dá clareiras e matas cerradas.
6. **Zonas protegidas.** À volta do spawn (o acampamento) e na borda da zona o chão nunca fica abaixo da água. No acampamento não há árvores.

As grelhas da v2 (clima e floresta) são sorteadas depois das do relevo, por isso o relevo de uma seed é igual ao da v1.

## Parâmetros

| Parâmetro | Onde | Valor | Efeito |
|---|---|---|---|
| `ALTURA_BASE` | `GeradorTerreno` | 10 | altura média do chão |
| `AMPLITUDE` | `GeradorTerreno` | 6 | o chão varia entre 4 e 16 |
| `CELULA_GRANDE` / `CELULA_PEQUENA` | `GeradorTerreno` | 32 / 8 | largura das colinas / das irregularidades |
| `PESO_GRANDE` | `GeradorTerreno` | 0,75 | peso das colinas na altura final |
| `CELULA_CLIMA` | `GeradorTerreno` | 48 | tamanho das zonas frias |
| `CELULA_FLORESTA` | `GeradorTerreno` | 24 | tamanho das clareiras e matas |
| `TAMANHO_TERRENO` | `VoxelWorld` | 128 | lado da zona gerada |
| `CAMADAS_TERRA` | `VoxelWorld` | 3 | blocos de terra entre o topo e a pedra |
| `NIVEL_AGUA` | `VoxelWorld` | 8 | até onde sobem os lagos |
| `ALTURA_PRAIA` / `LARGURA_PRAIA` | `VoxelWorld` | 1 / 3 | altura e largura das praias |
| `ALTURA_PICOS` | `VoxelWorld` | 14 | a partir daqui o topo é pedra |
| `LIMIAR_GELO` | `VoxelWorld` | 0,62 | frio a partir do qual os lagos gelam |
| `RAIO_ACAMPAMENTO` | `VoxelWorld` | 6 | clareira seca à volta do spawn |
| `CELULA` | `GeradorArvores` | 8 | uma árvore no máximo por célula |
| `PROBABILIDADE_MINIMA` / `MAXIMA` | `GeradorArvores` | 0,08 / 0,85 | árvores nas clareiras / nas matas |
| `TRONCO_MIN` / `TRONCO_MAX` | `GeradorArvores` | 4 / 6 | altura do tronco |

Com a seed 12345 cerca de 17 % do mapa fica debaixo de água (parte gelada), 9 % são praias e 3 % picos. Com outras seeds os lagos ocupam de 1 % a 17 %.

## Tipos de bloco

Além do ar e da pedra há 8 tipos de bloco. Cada um tem visual próprio, solidez (`isSolid`) e pelo menos uma propriedade funcional.

| Bloco | Sólido | O que faz |
|---|---|---|
| Relva (`GrassBlockType`) | sim | tapada por um bloco morre e passa a terra (`VoxelWorld.atualizarRelva`) |
| Terra (`DirtBlockType`) | sim | à superfície, com ar por cima, ganha relva com o tempo |
| Madeira (`WoodBlockType`) | sim | partida dá Madeira (material de crafting), que se volta a colocar |
| Folhas (`LeavesBlockType`) | sim | não contam como chão (`isGround`): os inimigos passam por baixo das copas |
| Areia (`SandBlockType`) | sim | cai se ficar sem nada por baixo; abranda quem anda por cima para 60 %; partida dá Areia |
| Gelo (`IceBlockType`) | sim | escorrega: o jogador demora a ganhar e a perder velocidade |
| Água (`WaterBlockType`) | não | espalha-se para baixo e para os lados; dentro dela anda-se a 50 % |
| Barricada (`BarricadeBlockType`) | sim | bloco de defesa: fere os inimigos encostados (10 de vida por segundo) |

Os efeitos de abrandar e ferir valem para o jogador e para os inimigos. Os inimigos sentem-nos através da interface `Terreno` (`getFatorVelocidade`, `getDanoPorSegundo`), sem saberem nada dos blocos.

## Partir e colocar blocos

- **Clique esquerdo** parte o bloco na mira. Madeira, pedra, areia e barricada largam o seu material no chão; o jogador apanha-o ao passar por cima.
- **Q** escolhe que bloco colocar, entre os itens colocáveis do inventário (`Colocavel`).
- **E** apontado a um bloco coloca o bloco escolhido encostado à face apontada e gasta uma unidade. Não se coloca um bloco dentro do jogador.

Um inimigo sobe degraus de 1 bloco, por isso:

- uma barricada sozinha é um obstáculo que o fere ao passar;
- uma parede de 2 blocos de altura obriga-o a dar a volta;
- um caminho de areia abranda-o.
