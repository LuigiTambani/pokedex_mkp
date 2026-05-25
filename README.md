## Pokedex Multiplatform

Projeto desenvolvido para a disciplina de Programação para Dispositivos Móveis II - UNIVALI.

### Integrantes

* Luigi Tambani
* Thiago Lazzarin

## Sobre o projeto

A M2 foi desenvolvida como continuação da M1, adicionando melhorias na arquitetura da aplicação, integração com API real e persistência local dos dados.

O projeto foi desenvolvido utilizando Kotlin Multiplatform e Compose Multiplatform.

## Melhorias implementadas na M2

* Integração com a PokeAPI
* Implementação de ViewModel e StateFlow
* Busca de Pokémons por nome
* Paginação da lista de Pokémons
* Tela de detalhes consumindo dados reais da API
* Salvamento local do time/favoritos
* Campo de local de captura
* Navegação entre telas
* Organização do projeto em camadas

## Estrutura do projeto

O projeto foi separado em camadas para facilitar a organização do código:

* `data`
* `remote`
* `local`
* `repository`
* `state`
* `viewmodel`
* `ui`

## Funcionalidades

* Listagem de Pokémons
* Busca por nome
* Tela de detalhes
* Adição ao time/favoritos
* Remoção do time
* Salvamento local dos dados
* Navegação entre telas


## Plataformas

* Android
* iOS
