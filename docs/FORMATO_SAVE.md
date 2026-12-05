# Formato do Ficheiro de Save — IscteCraft

## Escolha do Formato
O estado do jogo é guardado num ficheiro de texto estruturado (`savegame.txt`) em formato `chave=valor` (UTF-8). Este formato permite leitura direta para depuração, validação linha a linha durante o carregamento e lançamento de exceções específicas (`SaveCorrompidoException`) caso algum campo obrigatório falte ou tenha valores inválidos.

## O que se guarda e porquê
Para reconstruir o estado de uma sessão de jogo de forma determinística e completa, guardam-se os seguintes dados:

1. **Mundo (`seed`):** A semente numérica (`long`) usada pelo `GeradorTerreno`. Permite regenerar exatamente o mesmo relevo e distribuição inicial sem ter de gravar milhões de blocos individuais em disco.
2. **Progresso e Ciclo (`wave`, `fase`, `tempoFase`):** O número da onda atual (`int`), a fase do ciclo dia/noite (`DIA` ou `NOITE`) e o tempo decorrido na fase (`float`), garantindo que a dificuldade e o ambiente são retomados no momento exato.
3. **Estado do Jogador (`playerX`, `playerY`, `playerZ`, `vida`, `vidaMaxima`, `pontos`):** As coordenadas 3D da posição do jogador, a sua vida atual/máxima e a pontuação acumulada na sessão.
4. **Inventário (`inventario`):** Lista dos itens presentes nos slots do inventário no formato `TipoItem:quantidade` separados por ponto e vírgula (ex.: `WoodItem:5;StoneItem:3;HealthPotion:1`), permitindo restaurar os recursos e consumíveis do jogador.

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
    vidaMaxima=100
    pontos=350
    inventario=WoodItem:5;StoneItem:3;HealthPotion:1