# Mestrando

**Seu grimório digital para preparar e conduzir aventuras de Dungeons & Dragons.**

O Mestrando é um aplicativo Android pensado para ajudar mestres a organizar campanhas, preparar sessões e manter as informações da mesa reunidas em um só lugar. A proposta é ser uma ferramenta prática durante a preparação e também durante o jogo — sem depender de internet, contas ou servidores.

> **Princípio do projeto: tudo local.** Depois de instalado, o Mestrando deve funcionar sem conexão com a internet. Os dados e recursos necessários ficam no próprio dispositivo; não há backend remoto nem sincronização em nuvem.

---

## Organização de campanha e sessões

NPCs, cidades e dungeons são cadastrados no **Mundo da campanha** e ficam disponíveis em todas as sessões daquela campanha. Inimigos, loots e anotações continuam vinculados à sessão em que foram registrados.

Na atualização do banco de dados, NPCs, cidades e dungeons já cadastrados em sessões são transferidos automaticamente para a campanha correspondente, preservando seus dados. Os demais registros permanecem nas sessões.

## Mapa da campanha

Cada campanha pode ter uma imagem de mapa importada do aparelho. Cidades, NPCs e dungeons já cadastrados podem ser posicionados como marcadores, consultados e reposicionados por arraste. Retirar um marcador não exclui o cadastro do elemento. A imagem é copiada para o armazenamento privado do aplicativo e as posições são mantidas localmente no banco Room, sem depender de conexão ou serviço remoto.

## O que já existe

O projeto está em desenvolvimento e sua primeira versão está concentrada no fluxo principal do mestre.

- **Tela inicial:** entrada para as áreas de Mestre e Jogador. A área do jogador ainda está em desenvolvimento.
- **Campanhas:** criação, edição, listagem e exclusão de campanhas.
- **Edição de regras por campanha:** seleção entre D&D 5e (2014) e D&D 5e (2024).
- **Sessões:** organização de sessões dentro de cada campanha.
- **Registros da sessão:** criação guiada e edição de NPCs, inimigos, loots, dungeons, cidades e anotações.
- **Compêndios offline:** catálogos SRD 5.1 (2014) e SRD 5.2.1 (2024) empacotados no APK, com busca de criaturas, equipamentos e itens mágicos.
- **Persistência local:** campanhas, sessões e registros são armazenados no próprio aparelho usando Room e SQLite.

As categorias já oferecem formulários próprios. O nome permanece livre; os demais campos trazem classificações e sugestões. Ao selecionar uma criatura do compêndio, o Mestrando preenche automaticamente seus dados de combate. Ao selecionar equipamento ou item mágico, preenche as informações disponíveis no catálogo. Os detalhes são salvos no banco local e continuam editáveis.

## Uma experiência realmente offline

O funcionamento local não é um recurso opcional: é um requisito fundamental do Mestrando.

- Nenhuma funcionalidade essencial deve exigir internet.
- Não haverá dependência de APIs, serviços em nuvem ou servidores externos.
- O banco de dados fica no dispositivo.
- Os conteúdos necessários para uso deverão acompanhar a instalação do aplicativo.
- A arquitetura deve priorizar desempenho, uso eficiente de memória e armazenamento, inclusive em celulares modestos.

As ferramentas de desenvolvimento podem baixar dependências durante a compilação. Isso não significa que o aplicativo instalado precise de internet para funcionar.

## Compatibilidade com D&D

Cada campanha poderá escolher sua referência de regras:

- **D&D 5e — 2014**
- **D&D 5e — 2024**

Essa escolha será usada para orientar os conteúdos, atributos e ferramentas apresentados ao mestre. O objetivo é evitar misturar regras de edições diferentes dentro da mesma campanha.

O projeto não pretende reproduzir integralmente livros oficiais. Os materiais de referência serão desenvolvidos com conteúdo próprio e fontes de regras cujo uso seja permitido, respeitando as licenças aplicáveis.

## Criação guiada e compêndio offline

Cada categoria possui campos específicos:

- **NPCs:** tipo, relação com o grupo, atitude inicial, espécie conforme a edição, papel, aparência, personalidade, motivação, ideal, vínculo, fraqueza e segredo.
- **Inimigos:** pesquisa no bestiário SRD, tipo, tamanho, ND, CA, PV, deslocamento, atributos, sentidos, resistências, características, ações e tática. A seleção de uma criatura preenche automaticamente os dados disponíveis.
- **Loots:** pesquisa de equipamentos e itens mágicos, categoria, raridade, valor, peso, sintonia, propriedades, maldição, origem e estado.
- **Dungeons:** tipo, ambiente, propósito, dimensão, perigo, entradas, áreas, perigos ambientais, armadilhas, enigmas, facções, encontros, chefe, tesouro e atmosfera.
- **Cidades:** porte, população, governo, economia, leis, defesa, bairros, pontos de interesse, facções, liderança, conflitos, ganchos e serviços.
- **Anotações:** tipo, prioridade, visibilidade e relação com outros elementos.

Os catálogos são incorporados à instalação e consultados localmente. Não há chamadas de API nem downloads durante o uso. O idioma padrão do catálogo é Português (Brasil), com opção de alternar para inglês nas Configurações. Nomes de criaturas e boa parte dos itens/equipamentos, além de tamanhos, tipos, atributos, sentidos, deslocamentos, categorias e raridades, têm localização em português. A cobertura atual dos nomes é de 88,6% das criaturas e 65,8% dos itens/equipamentos no SRD 5.1 (2014), e 90,0% das criaturas e 70,3% dos itens/equipamentos no SRD 5.2.1 (2024). Esses percentuais se referem apenas aos nomes; quando um nome ainda não possui tradução cadastrada, o original é mantido. As descrições extensas de ações, características e itens continuam no inglês original; elas não são traduzidas automaticamente nem dependem de serviços externos. O mestre pode editar os dados e também criar conteúdo próprio.

Os catálogos incluem, por edição, criaturas, itens mágicos, equipamentos, espécies, magias e condições do SRD. Eles não representam a totalidade dos livros comerciais de D&D: somente conteúdo de referência disponibilizado sob licença compatível é incorporado. A localização PT-BR é uma camada de apresentação do Mestrando; os arquivos originais do SRD permanecem preservados. A atribuição e as licenças estão em `app/src/main/assets/SRD_ATTRIBUTION.txt`.

## Tecnologias

- **Kotlin** — linguagem principal.
- **Jetpack Compose** — interface Android.
- **Material 3** — componentes visuais.
- **Navigation Compose** — navegação entre telas.
- **ViewModel** — estado e lógica de interface.
- **Room / SQLite** — banco de dados local.

## Estrutura do projeto

```
app/
└── src/main/java/com/mestrando/app/
    ├── data/   # Entidades, DAOs e banco de dados local
    ├── ui/     # Telas, componentes e ViewModel
    └── MainActivity.kt
```

## Como executar

Para abrir e compilar o projeto:

1. Instale o Android Studio.
2. Tenha o JDK 17 e o Android SDK 35 disponíveis.
3. Abra a pasta do repositório no Android Studio.
4. Aguarde a sincronização do Gradle.
5. Execute a configuração `app` em um emulador ou dispositivo Android.

**Requisitos do aplicativo:** Android 8.0 (API 26) ou superior.

Para gerar uma versão de depuração pelo terminal:

```bash
./gradlew assembleDebug
```

No Windows:

```bat
gradlew.bat assembleDebug
```

O APK de depuração é gerado em:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Próximos passos

O desenvolvimento seguirá em etapas, priorizando utilidade real para o mestre:

- Ferramentas guiadas para criação e organização de NPCs.
- Cadastro de criaturas com atributos e informações de combate.
- Criação de itens, tesouros e recompensas.
- Preparação de dungeons, cidades e encontros.
- Conteúdo adequado às regras de 2014 ou 2024.
- Melhorias de interface, acessibilidade e desempenho.
- Expansão futura da área do jogador, mantendo o funcionamento local.

## Estado do projeto

O Mestrando está em fase inicial de desenvolvimento. As funcionalidades listadas em **O que já existe** representam a base atual; os próximos passos são objetivos de desenvolvimento, não recursos já concluídos.

---

**Mestrando — prepare melhor. Conduza sua aventura.**

<!-- temporary CI trigger -->
