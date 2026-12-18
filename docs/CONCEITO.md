# Conceito do Jogo — IscteCraft: Noites na Floresta

> Documento vivo. Decisões de design tomadas pelo grupo; alterações via Pull Request.

## Em uma frase

Uma floresta gerada por seed onde, **de dia**, recolhes materiais, fazes crafting e alteras o terreno para te defenderes, e **à noite** sobrevives a **25 waves** de inimigos cada vez mais fortes, com um **boss a cada 5 waves** e um **boss final na wave 25**.

## Loop de jogo

```
DIA  → explorar · recolher (madeira, folhas, pedra…) · crafting · construir defesas · comprar na shop
NOITE → wave de inimigos · combate corpo a corpo · ganhar points e drops
         ↓
      wave seguinte (mais difícil) … wave 5, 10, 15, 20 = boss · wave 25 = boss final
```

- **Vitória:** derrotar o boss final da wave 25.
- **Derrota:** a vida do jogador chega a 0. O highscore regista até onde chegou.

## Decisões fechadas

| Tema | Decisão |
|---|---|
| Estrutura | Fases de dia (preparar) e noite (wave) |
| Nº de waves | 25, dificuldade crescente; boss nas waves 5, 10, 15, 20; boss final na 25 |
| Combate | Só corpo a corpo |
| Economia | Só **points** (sem minérios). Ganham-se a matar inimigos e a sobreviver a waves |
| Ambiente | Floresta; o jogador pode alterar o terreno (partir/colocar blocos) |

## Inimigos e bosses

Todos os inimigos são uma máquina de estados (`EstadoInimigo`): cada tipo decide o que faz em cada estado e quando muda.

| Inimigo | Waves | Como se distingue | Estados |
|---|---|---|---|
| Zombie | todas | Lento e resistente; fica a bater enquanto o jogador está ao alcance | parado → perseguir → atacar |
| Aranha | a partir da 3 (15 % → 40 % dos inimigos) | Rápida e frágil; anda aos ziguezagues, morde e foge | parado → perseguir → atacar → recuar |
| **Brutamontes** (boss) | 5 e 15 | Enorme e lento; pancada no chão em área, com aviso (pisca) e descanso depois | perseguir → preparar → descansar |
| **Rainha Aranha** (boss) | 10 e 20 | Invoca aranhas de tempos a tempos; entre invocações morde e recua | invocar → perseguir → atacar → recuar |
| **Senhor da Floresta** (boss final) | 25 | 3 fases: pancadas; + invoca zombies; enfurecido + investidas (se bater numa parede fica atordoado) | todos os anteriores + investida |

- Numa wave de boss o boss aparece primeiro e a wave traz metade dos inimigos normais; o bónus da wave é a dobrar.
- Com menos de metade da vida (no boss final, na última fase) o boss fica **enfurecido**: mais rápido e com os olhos vermelhos.
- Os lacaios invocados juntam-se à wave (têm de ser mortos para a limpar).
- Derrotar o Senhor da Floresta é a vitória.

## Como cada sistema contribui (e não se sobrepõe)

| Sistema | Função no jogo | Pilar da rubrica |
|---|---|---|
| Crafting | Com materiais do mapa e drops: gear base, blocos de defesa, consumíveis | C |
| Shop (vendedor aliado) | Com points: gear superior e itens que não se fazem | D (aliado "trocar"), B |
| Drops raros | Ingredientes especiais para as receitas mais fortes | B, C |
| Blocos funcionais | Defesa: blocos que abrandam ou ferem inimigos, paredes | A |
| Geração | Floresta com relevo e árvores, determinística por seed | E |
| Pontuação vs. saldo | **Pontuação total** (só sobe, vai para o highscore) separada do **saldo** (o que se gasta na shop) | F |

## A decidir em grupo

- [x] Lista final dos ≥ 4 blocos novos e a propriedade funcional de cada um — 8 blocos, ver `docs/GERACAO.md`
- [x] Tipos de inimigos (≥ 2) e como se distinguem (velocidade, vida, dano, comportamento) — ver "Inimigos e bosses"
- [x] Os 2 aliados — Vendedor (loja com points, tecla B/F) e Curandeiro (segue o jogador e cura-o)
- [x] As ≥ 4 receitas de crafting — 5: Espada de Madeira (3 madeira), Machado de Pedra (2 madeira + 3 pedra), Barricada (2 madeira + 2 pedra), Poção de Vida (1 essência noturna + 1 madeira), Lança de Caçador (2 madeira + 2 pedra + 1 presa de monstro)
- [x] Catálogo e preços da shop — Poção de Vida 30, Espada Reforçada 100, Pacote de Madeira (x5) 20, Pacote de Pedra (x5) 25
- [x] O que torna cada boss diferente — ver "Inimigos e bosses"
- [x] Critério exato do highscore — quem venceu, depois wave alcançada, depois pontuação total, em empate o mais antigo (top 10, `docs/FORMATO_SAVE.md`)
- [ ] Nome final do jogo
