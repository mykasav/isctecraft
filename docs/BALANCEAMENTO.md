# Balanceamento das 25 waves

Valores tirados do código atual: `Wave`, `Dificuldade`, `PlanoWaves` e os construtores de cada inimigo. Se mudarem uma constante, a tabela deixa de bater certo. Foi gerada com um pequeno programa que cria cada wave e lê os valores dos inimigos.

## Regras

- **Inimigos por wave:** 3 + 2 × (wave − 1). Numa wave de boss (5, 10, 15, 20, 25) vêm o boss e metade dos normais.
- **Dificuldade** (`Dificuldade.daWave`), por cada wave a seguir à 1:
  - vida +15 %;
  - dano +10 %;
  - velocidade +3 %, com um máximo de ×1,6, para os inimigos nunca ficarem mais rápidos do que o jogador, que anda a 8 e corre a 13,6.
- **Aranhas:** a partir da wave 3, primeiro 15 % dos inimigos normais, +3 % por wave, até 40 %.
- **Spawn:** um inimigo a cada 3 s na wave 1, menos 0,1 s por wave, até 0,8 s.
- **Bónus** por limpar a wave antes de amanhecer: 25 × wave, a dobrar nas waves de boss.
- **Points por inimigo:** zombie 10, aranha 15, Brutamontes 150, Rainha Aranha 250, Senhor da Floresta 1000.
- **Duração:** dia 180 s, noite 120 s.

## Tabela

| Wave | Inimigos | Aranhas | Zombie (vida/dano/vel.) | Aranha (vida/dano/vel.) | Boss (vida/dano) | Spawn (s) | Bónus |
|---|---|---|---|---|---|---|---|
| 1 | 3 | - | 30 / 8 / 2.5 | - | - | 3.0 | 25 |
| 2 | 5 | - | 35 / 9 / 2.6 | - | - | 2.9 | 50 |
| 3 | 7 | 15 % | 39 / 10 / 2.6 | 23 / 7 / 4.8 | - | 2.8 | 75 |
| 4 | 9 | 18 % | 44 / 10 / 2.7 | 26 / 8 / 4.9 | - | 2.7 | 100 |
| 5 | 6 (1 boss) | 21 % | 48 / 11 / 2.8 | 29 / 8 / 5.0 | **Brutamontes** 320 / 28 | 2.6 | 250 |
| 6 | 13 | 24 % | 53 / 12 / 2.9 | 32 / 9 / 5.2 | - | 2.5 | 150 |
| 7 | 15 | 27 % | 57 / 13 / 2.9 | 34 / 10 / 5.3 | - | 2.4 | 175 |
| 8 | 17 | 30 % | 62 / 14 / 3.0 | 37 / 10 / 5.4 | - | 2.3 | 200 |
| 9 | 19 | 33 % | 66 / 14 / 3.1 | 40 / 11 / 5.6 | - | 2.2 | 225 |
| 10 | 11 (1 boss) | 36 % | 71 / 15 / 3.2 | 42 / 11 / 5.7 | **Rainha Aranha** 399 / 27 | 2.1 | 500 |
| 11 | 23 | 39 % | 75 / 16 / 3.3 | 45 / 12 / 5.8 | - | 2.0 | 275 |
| 12 | 25 | 40 % | 80 / 17 / 3.3 | 48 / 13 / 6.0 | - | 1.9 | 300 |
| 13 | 27 | 40 % | 84 / 18 / 3.4 | 50 / 13 / 6.1 | - | 1.8 | 325 |
| 14 | 29 | 40 % | 89 / 18 / 3.5 | 53 / 14 / 6.3 | - | 1.7 | 350 |
| 15 | 16 (1 boss) | 40 % | 93 / 19 / 3.5 | 56 / 14 / 6.4 | **Brutamontes** 620 / 48 | 1.6 | 750 |
| 16 | 33 | 40 % | 98 / 20 / 3.6 | 59 / 15 / 6.5 | - | 1.5 | 400 |
| 17 | 35 | 40 % | 102 / 21 / 3.7 | 61 / 16 / 6.7 | - | 1.4 | 425 |
| 18 | 37 | 40 % | 107 / 22 / 3.8 | 64 / 16 / 6.8 | - | 1.3 | 450 |
| 19 | 39 | 40 % | 111 / 22 / 3.8 | 67 / 17 / 6.9 | - | 1.2 | 475 |
| 20 | 21 (1 boss) | 40 % | 116 / 23 / 3.9 | 69 / 17 / 7.1 | **Rainha Aranha** 655 / 41 | 1.1 | 1000 |
| 21 | 43 | 40 % | 120 / 24 / 4.0 | 72 / 18 / 7.2 | - | 1.0 | 525 |
| 22 | 45 | 40 % | 125 / 25 / 4.0 | 75 / 19 / 7.2 | - | 0.9 | 550 |
| 23 | 47 | 40 % | 129 / 26 / 4.0 | 77 / 19 / 7.2 | - | 0.8 | 575 |
| 24 | 49 | 40 % | 134 / 26 / 4.0 | 80 / 20 / 7.2 | - | 0.8 | 600 |
| 25 | 26 (1 boss) | 40 % | 138 / 27 / 4.0 | 83 / 20 / 7.2 | **Senhor da Floresta** 1472 / 61 | 0.8 | 1250 |

## Armas: golpes para matar

O jogador bate de 0,5 em 0,5 s com a arma mais forte que tiver.

| Arma | Dano | Durabilidade | Zombie w1 (30) | Zombie w10 (71) | Zombie w25 (138) | Boss final (1472) |
|---|---|---|---|---|---|---|
| Punhos | 5 | ∞ | 6 | 15 | 28 | 295 |
| Espada de Madeira | 12 | 30 | 3 | 6 | 12 | 123 |
| Machado de Pedra | 20 | 45 | 2 | 4 | 7 | 74 |
| Lança de Caçador | 28 | 60 | 2 | 3 | 5 | 53 |
| Espada Reforçada | 35 | 80 | 1 | 3 | 4 | 43 |

## Observações (para afinar a jogar)

- **Até à wave 10** a curva está suave: as armas de crafting chegam, e os bosses têm aviso antes do golpe forte e descanso depois.
- **Waves 21–24** são as mais duras: 43–49 inimigos com zombies de 120–134 de vida. Com a Espada Reforçada são ~4 golpes (2 s) por zombie, o que dá ~90 s de golpes numa noite de 120 s. Limpar estas waves para ganhar o bónus é quase impossível sem defesas: barricadas de espinhos e caminhos de areia, que existem desde o PR #20. Se ao jogar for demasiado, os ajustes mais simples são:
  - baixar `INIMIGOS_POR_WAVE` de 2 para 1,5 (arredondado);
  - ou baixar `AUMENTO_VIDA` de 15 % para 12 %.
- **O jogador tem sempre 100 de vida.** Na wave 25 o zombie tira 27 e o Senhor da Floresta 61 (a investida tira 91). Por isso as poções e o curandeiro são essenciais no fim. Também se pode pôr uma armadura ou um aumento de vida máxima na loja.
- **Armas a partir de meio do jogo:** a durabilidade da Espada Reforçada (80) dá para o boss final (43 golpes), mas não sobra para a wave inteira. Convém ter duas armas.
- **Points:** limpar todas as waves dá 10 000 points em bónus, mais cerca de 9 000 pelos inimigos (1 800 dos bosses). Os preços da loja devem ser vistos em relação a estes valores.

---

## Economia, receitas, loja e loot (Pilares B e C — Miguel)

Valores tirados diretamente de `CraftingManager`, `Shop`, `LootTable`, `MeleeWeapon` e `HealerNpc`. Não foram alteradas constantes no código (funcionalidades congeladas); abaixo ficam os números atuais e as recomendações de afinação.

### Receitas de crafting (`CraftingManager`)

| Receita (`id`) | Resultado | Ingredientes | Efeito / Stats | Origem dos materiais |
|---|---|---|---|---|
| `espada_madeira` | Espada de Madeira (`WoodenSword`) | 3× Madeira | 12 dano · 30 durab. (360 dano total) | Recolha no mundo / loot comum |
| `machado_pedra` | Machado de Pedra (`StoneAxe`) | 2× Madeira + 3× Pedra | 20 dano · 45 durab. (900 dano total) | Recolha no mundo / loot comum |
| `barricada` | Barricada de Madeira (`BarricadeItem`, ×1) | 2× Madeira + 2× Pedra | Bloco de defesa (10 dano/s ao encosto) | Recolha no mundo / loot comum |
| `pocao_vida` | Poção de Vida (`HealthPotion`) | 1× Essência Noturna + 1× Madeira | Restaura 35 HP | Loot raro (`NightEssenceItem`) + recolha |
| `lanca_cacador` | Lança de Caçador (`HunterSpear`) | 2× Madeira + 2× Pedra + 1× Presa de Monstro | 28 dano · 60 durab. (1 680 dano total) | Recolha + loot incomum (`MonsterFangItem`) |

### Preços da loja (`Shop` — vendedor aliado `VendorNpc`)

| Artigo (`id`) | Item | Preço (points) | Efeito / Equivalência | Em que wave se paga sozinho |
|---|---|---|---|---|
| `pack_madeira` | Madeira (×5) | 20 | 4 points / unidade | Wave 1 (~55 pts) |
| `pack_pedra` | Pedra (×5) | 25 | 5 points / unidade | Wave 1 (~55 pts) |
| `pocao_vida` | Poção de Vida (50 HP) | 30 | 0,6 points / HP | Wave 1 (~55 pts) |
| `espada_reforcada` | Espada Reforçada (`ReinforcedSword`) | 100 | 35 dano · 80 durab. (2 800 dano total) | **Wave 2** (~155 pts acumulados) |

### Economia de points e drops esperados (25 waves, sem lacaios invocados)

Valores aproximados usando a proporção média de aranhas por wave (`PlanoWaves`) e a `LootTable` (`DEFAULT_DROP_CHANCE = 0,70`).

| Wave | Inimigos (normais + boss) | Bónus | Points inim. (aprox.) | Points wave | Points acum. | Presas (esp.) | Essências (esp.) | Poções épicas (esp.) |
|---|---|---|---|---|---|---|---|---|
| 1 | 3 | 25 | 30 | 55 | 55 | 0,59 | 0,34 | 0,13 |
| 2 | 5 | 50 | 50 | 100 | 155 | 0,98 | 0,56 | 0,21 |
| 3 | 7 | 75 | 75 | 150 | 305 | 1,37 | 0,78 | 0,29 |
| 4 | 9 | 100 | 98 | 198 | 503 | 1,76 | 1,01 | 0,38 |
| 5 | 5 + Brutamontes | 250 | 205 | 455 | 958 | 1,18 | 0,67 | 0,25 |
| 6 | 13 | 150 | 146 | 296 | 1 254 | 2,55 | 1,46 | 0,55 |
| 7 | 15 | 175 | 170 | 345 | 1 599 | 2,94 | 1,68 | 0,63 |
| 8 | 17 | 200 | 196 | 396 | 1 995 | 3,33 | 1,90 | 0,71 |
| 9 | 19 | 225 | 221 | 446 | 2 441 | 3,72 | 2,13 | 0,80 |
| 10 | 10 + Rainha | 500 | 368 | 868 | 3 309 | 2,16 | 1,23 | 0,46 |
| 11 | 23 | 275 | 275 | 550 | 3 859 | 4,51 | 2,58 | 0,97 |
| 12 | 25 | 300 | 300 | 600 | 4 459 | 4,90 | 2,80 | 1,05 |
| 13 | 27 | 325 | 324 | 649 | 5 108 | 5,29 | 3,02 | 1,13 |
| 14 | 29 | 350 | 348 | 698 | 5 806 | 5,68 | 3,25 | 1,22 |
| 15 | 15 + Brutamontes | 750 | 330 | 1 080 | 6 886 | 3,14 | 1,79 | 0,67 |
| 16 | 33 | 400 | 396 | 796 | 7 682 | 6,47 | 3,70 | 1,39 |
| 17 | 35 | 425 | 420 | 845 | 8 527 | 6,86 | 3,92 | 1,47 |
| 18 | 37 | 450 | 444 | 894 | 9 421 | 7,25 | 4,14 | 1,55 |
| 19 | 39 | 475 | 468 | 943 | 10 364 | 7,64 | 4,37 | 1,64 |
| 20 | 20 + Rainha | 1 000 | 490 | 1 490 | 11 854 | 4,12 | 2,35 | 0,88 |
| 21 | 43 | 525 | 516 | 1 041 | 12 895 | 8,43 | 4,82 | 1,81 |
| 22 | 45 | 550 | 540 | 1 090 | 13 985 | 8,82 | 5,04 | 1,89 |
| 23 | 47 | 575 | 564 | 1 139 | 15 124 | 9,21 | 5,26 | 1,97 |
| 24 | 49 | 600 | 588 | 1 188 | 16 312 | 9,60 | 5,49 | 2,06 |
| 25 | 25 + Senhor | 1 250 | 1 300 | 2 550 | 18 862 | 5,10 | 2,91 | 1,09 |
| **Total** | **600 (sem lacaios)** | **10 000** | **~8 862** | **~18 862** | **~18 862** | **~117,6** | **~67,2** | **~25,2** |

### Tabela de loot por raridade (`LootTable`)

Probabilidade base de cair um drop ao morrer um inimigo: **70 %** (soma dos pesos = **100**).

| Entrada (`id`) | Item | Raridade | Peso | Qtd. | Chance efetiva / inimigo |
|---|---|---|---|---|---|
| `drop_madeira` | Madeira | Comum | 30 | 1–2 | 21,0 % |
| `drop_pedra` | Pedra | Comum | 20 | 1–2 | 14,0 % |
| `drop_presa` | Presa de Monstro | Incomum | 28 | 1 | 19,6 % |
| `drop_essencia` | Essência Noturna | Raro | 16 | 1 | 11,2 % |
| `drop_pocao` | Poção de Vida (40 HP) | Épico | 6 | 1 | 4,2 % |

### Fontes de cura (`HealthPotion` e `HealerNpc`)

| Fonte | Cura | Custo / Recarga | Observação |
|---|---|---|---|
| `HealerNpc` (aliado) | +25 HP | Grátis · recarga 10 s | Até 150 HP/min perto do acampamento |
| Poção de crafting (`pocao_vida`) | +35 HP | 1 Essência Noturna + 1 Madeira | Valor médio abaixo da poção da loja |
| Poção épica (`drop_pocao`) | +40 HP | Drop raro (4,2 % / inimigo) | ~25 esperadas em 25 waves |
| Poção da loja (`pocao_vida`) | +50 HP | 30 points | Melhor cura imediata; acessível desde a wave 1 |

### Capacidade de dano total das armas vs. HP total das waves

| Arma | Dano | Durabilidade | Dano total | Waves cobertas com 1 unidade |
|---|---|---|---|---|
| Espada de Madeira | 12 | 30 | 360 | Waves 1–3 (~90 a ~240 HP) |
| Machado de Pedra | 20 | 45 | 900 | Até à wave 5 (~541 HP) |
| Lança de Caçador | 28 | 60 | 1 680 | Até à wave 10 (~993 HP) |
| Espada Reforçada | 35 | 80 | 2 800 | Até à wave 20 (~2 599 HP); **insuficiente** sozinha para a 24 (~5 486 HP) e 25 (~4 372 HP) |

### Recomendações de balanceamento (para o grupo rever)

- **Espada Reforçada demasiado barata na loja:** com 100 points pode ser comprada logo no fim da **wave 2** (~155 points acumulados), saltando `WoodenSword`, `StoneAxe` e `HunterSpear`. Sugestão: subir o preço para **400–600 points** (acessível por volta das waves 4–5).
- **Poções da loja e pacotes de recursos:** com 18 862 points ao longo de 25 waves, 30 points por poção (50 HP) fica quase simbólico a partir da wave 6. Sugestão: manter acessível no início ou escalar para **50–60 points** e pacotes para **35–40 points** se quiserem maior pressão económica.
- **Barricada de crafting cara para o fim do jogo:** 2 Madeira + 2 Pedra devolvem apenas 1 unidade (`BarricadeItem(1)`). Para viabilizar as defesas exigidas nas waves 21–24, sugestão: produzir **2–3 unidades** por receita ou baixar o custo para 1 Madeira + 1 Pedra.
- **Presa de Monstro abundante:** 19,6 % efetivos (~1 a cada 5 inimigos) geram ~118 presas em 25 waves, mas só existe 1 receita (`lanca_cacador`). Sugestão: baixar o peso da `Presa de Monstro` (ex.: 15–18) e aumentar `Madeira`/`Pedra`, ou criar outra receita/uso.
- **Poção de crafting vs. loja:** a poção fabricada com um drop raro cura menos (35 HP) do que a comprada (50 HP). Sugestão: aumentar a poção de crafting para **50–60 HP** para recompensar a recolha de `Essência Noturna`.
- **Durabilidade nas waves finais:** como as waves 24 (~5 486 HP) e 25 (~4 372 HP) excedem os 2 800 de dano de uma `Espada Reforçada`, o jogador precisa de levar **≥ 2 armas** (e usar barricadas/areia).

### Blocos de defesa (Pilar A)

Valores de `BarricadeBlockType`, `SandBlockType` e `WaterBlockType`. Os blocos partidos com o rato vão para o inventário (`TipoBloco`) e podem ser colocados outra vez; a barricada também se fabrica (`barricada`).

| Bloco | Efeito | Como se obtém |
|---|---|---|
| Barricada de espinhos | 10 de dano por segundo a quem lhe encostar | Receita `barricada` (2× Madeira + 2× Pedra → 1) ou partir uma barricada já colocada |
| Areia | Velocidade × 0,6 (60 %) ao andar por cima (inimigos e jogador) | Partir blocos de areia do mundo |
| Água | Velocidade × 0,5 (50 %) dentro de água (inimigos e jogador) | Faz parte do mundo gerado (não se apanha) |

Uma barricada sozinha tira 10 de vida por segundo: mata um zombie da wave 1 (30) em 3 s, mas um da wave 25 (138) precisa de quase 14 s. Por isso, no fim do jogo, as barricadas servem para segurar os inimigos num ponto enquanto o jogador ataca, e a areia à frente delas faz com que fiquem mais tempo a levar dano.
