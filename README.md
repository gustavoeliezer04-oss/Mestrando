# Mestrando

**Seu grimório digital para preparar e conduzir aventuras de Dungeons & Dragons.**

O Mestrando é um aplicativo Android pensado para ajudar mestres a organizar campanhas, preparar sessões e manter as informações da mesa reunidas em um só lugar. A proposta é ser uma ferramenta prática durante a preparação e também durante o jogo — sem depender de internet, contas ou servidores.

> **Princípio do projeto: tudo local.** Depois de instalado, o Mestrando deve funcionar sem conexão com a internet. Os dados e recursos necessários ficam no próprio dispositivo; não há backend remoto nem sincronização em nuvem.

---

## O que já existe

O projeto está em desenvolvimento e sua primeira versão está concentrada no fluxo principal do mestre.

- **Tela inicial:** entrada para as áreas de Mestre e Jogador. A área do jogador ainda está em desenvolvimento.
- **Campanhas:** criação, edição, listagem e exclusão de campanhas.
- **Edição de regras por campanha:** seleção entre D&D 5e (2014) e D&D 5e (2024).
- **Sessões:** organização de sessões dentro de cada campanha.
- **Registros da sessão:** espaço para organizar NPCs, inimigos, tesouros (loots), dungeons, cidades e anotações.
- **Persistência local:** campanhas, sessões e registros são armazenados no próprio aparelho usando Room e SQLite.

O conteúdo e as ferramentas de cada categoria ainda serão ampliados. A ideia é que o mestre não precise começar com páginas em branco: o aplicativo deverá oferecer estruturas guiadas, campos relevantes e opções adequadas à edição de regras escolhida.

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
