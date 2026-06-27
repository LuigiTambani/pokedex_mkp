# Pokédex Multiplatform

Projeto desenvolvido para a disciplina de Programação para Dispositivos Móveis II - UNIVALI.

## Funcionalidades

- Lista de Pokémons em grid
- Tela de detalhes com imagem, stats e descrição
- Adição de Pokémons ao time
- Visualização do time
- Navegação entre telas
- Estrutura multiplataforma (Kotlin Multiplatform)

## Tecnologias

- Kotlin Multiplatform (KMP)
- Jetpack Compose
- Navigation Compose
- Coil (imagens)

## Plataformas

- Android ✔
- iOS ✔

## Observação

O projeto utiliza expect/actual para diferenciação de UI entre plataformas.

## Trabalho M3

Evolução da Pokédex Multiplatform com captura usando recursos nativos:

- Solicitação de permissões em tempo de execução para câmera e localização
- Captura de foto com a câmera nativa do Android
- Registro automático de latitude e longitude no momento da captura
- Persistência local dos campos `latitude`, `longitude` e `photo_path`
- Tela de detalhes do time com foto e coordenadas da captura

## Integrantes

- Luigi Tambani
- Thiago Lazzarin
