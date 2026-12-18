# Formato do Ficheiro de Save — IscteCraft

## Escolha do Formato
O estado do jogo é guardado num ficheiro de texto estruturado (`saves/savegame.txt`) em formato `chave=valor` (UTF-8). Este formato permite leitura direta para depuração, validação linha a linha durante o carregamento e lançamento de exceções específicas (`SaveCorrompidoException`) caso algum campo obrigatório falte ou tenha valores inválidos.

## O que se guarda e porquê
Para reconstruir o estado de uma sessão de jogo de forma determinística e completa, guardam-se os seguintes dados:

1. **Mundo (`seed`):** A semente numérica (`long`) usada pelo `GeradorTerreno`. Permite regenerar exatamente o mesmo relevo e as mesmas árvores sem ter de gravar milhões de blocos individuais em disco.
2. **Progresso e Ciclo (`wave`, `fase`, `tempoFase`):** O número da noite atual (`int`; a noite N traz a wave N), a fase do ciclo dia/noite (`DIA` ou `NOITE`) e o tempo decorrido na fase (`float`). Ao carregar, o `GestorFases` avisa os ouvintes: se o save for de noite, a wave dessa noite recomeça desde o início.
3. **Estado do Jogador (`playerX`, `playerY`, `playerZ`, `vida`):** As coordenadas 3D da posição do jogador e a sua vida atual.
4. **Points (`pontosTotal`, `pontosSaldo`):** A pontuação total acumulada (usada no highscore, nunca diminui) e o saldo gastável na loja do vendedor. O saldo nunca pode ser maior do que o total.
5. **Inventário (`inventario`):** Os itens dos slots, separados por ponto e vírgula, no formato `Tipo:valor`. O valor depende do tipo de item:
   - itens empilháveis (`WoodItem`, `StoneItem`, `BarricadeItem`): quantidade;
   - armas (`WoodenSword`, `StoneAxe`, `ReinforcedSword`): durabilidade restante;
   - poções (`HealthPotion`): quantidade de cura.

   Um item sem valor (`Tipo`) é criado com os valores por omissão. Um tipo desconhecido ou um valor inválido lança `SaveCorrompidoException` e o jogador não é alterado.

## Exemplo de Ficheiro (`savegame.txt`)

    # IscteCraft Save File v1
    seed=123456789
    wave=2
    fase=DIA
    tempoFase=45.5
    playerX=10.0
    playerY=25.0
    playerZ=-4.5
    vida=80
    pontosTotal=350
    pontosSaldo=120
    inventario=WoodItem:5;StoneItem:3;HealthPotion:50;WoodenSword:28

## Highscores (`highscores.txt`)

Os melhores resultados ficam num ficheiro à parte, `saves/highscores.txt`, que não se apaga quando se começa um jogo novo. Cada linha é um resultado:

    nome;wave;pontuacao;venceu;data

| Campo | Exemplo | Significado |
|---|---|---|
| `nome` | `Jogador` | quem jogou (não pode ter `;`) |
| `wave` | `12` | a wave a que chegou |
| `pontuacao` | `1500` | pontuação total (os points ganhos, não o saldo) |
| `venceu` | `false` | `true` se derrotou o boss final |
| `data` | `2026-12-18` | dia do jogo (AAAA-MM-DD) |

**Ordem do ranking:** primeiro quem venceu, depois a wave mais alta, depois a pontuação mais alta. Em empate fica à frente o resultado mais antigo.

**Top-N com fila:** a `TabelaHighscores` guarda os 10 melhores numa `PriorityQueue` ordenada ao contrário (a cabeça é o pior). Quando entra um resultado e a tabela passa de 10, `poll()` tira o pior.

**Erros:**
- Se o ficheiro não existe, a tabela começa vazia (primeiro jogo).
- Uma linha mal formada lança `SaveCorrompidoException`, com o número da linha.

Exemplo:

    # IscteCraft Highscores (nome;wave;pontuacao;venceu;data)
    Jogador;25;9000;true;2026-12-19
    Jogador;7;640;false;2026-12-18
