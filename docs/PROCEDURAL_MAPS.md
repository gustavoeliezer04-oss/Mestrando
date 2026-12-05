# Mapas procedurais da campanha

O mapa é gerado e desenhado localmente pelo Canvas do Jetpack Compose. Não há imagens de fundo, downloads, serviços externos ou bibliotecas adicionais.

## Níveis

- Continente: grade 32 × 22; recebe marcadores de cidades e dungeons.
- Cidade ou dungeon: grade local 24 × 18; recebe marcadores de NPCs.
- O botão de retorno leva novamente ao continente.

## Edição e desempenho

Cada célula guarda um índice de terreno. O toque altera somente a célula selecionada; o Canvas redesenha a grade e os marcadores. A geração inicial é determinística, então o mapa não muda ao reabrir a campanha. O estado editado é salvo no JSON da tabela `campaign_maps`, por campanha. A quantidade de células é limitada (704 no continente e 432 por mapa local).

## Dados

A chave `continent` representa o mapa geral. Cada mapa local usa o ID da cidade ou dungeon. Marcadores guardam o ID do cadastro e a posição em coluna/linha; retirar um marcador não remove o cadastro original. Os NPCs ficam no mapa local onde foram posicionados.

## Leitura visual

O gerador agrupa terrenos em regiões reconhecíveis. A visualização usa símbolos de árvores, montanhas, construções e marcadores, com ruas contínuas nos mapas urbanos e salas conectadas nas dungeons. Mapas antigos do continente recebem suavização visual ao serem exibidos.
