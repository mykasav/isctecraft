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
