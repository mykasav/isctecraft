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
