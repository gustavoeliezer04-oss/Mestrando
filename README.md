# Mestrando

Aplicativo Android para organização de campanhas de Dungeons & Dragons, começando por uma experiência focada no mestre.

## MVP atual
- Criar e listar campanhas.
- Criar e listar sessões dentro de cada campanha.
- Organizar itens de cada sessão em NPCs, inimigos, loots, dungeons, cidades e anotações.
- Armazenamento local com Room/SQLite: funciona offline.

## Tecnologias
Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room e ViewModel.

## Abrir o projeto
Abra a pasta raiz no Android Studio recente, com JDK 17 e Android SDK 35 instalados. O Gradle sincronizará as dependências declaradas nos arquivos de build.

O projeto está no estágio inicial do MVP. Ainda não há sincronização em nuvem, contas, fichas de personagem ou ferramentas de mesa virtual.

## Estrutura
- `app/src/main/java/com/mestrando/app/data`: entidades, DAO e banco local.
- `app/src/main/java/com/mestrando/app/ui`: telas e ViewModel.
