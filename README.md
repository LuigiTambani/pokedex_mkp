# Pokedex Multiplatform

Projeto Kotlin Multiplatform desenvolvido para a disciplina de Programacao para Dispositivos Moveis II - UNIVALI.

## M2

A M2 evolui a primeira versao da Pokedex com arquitetura em camadas, ViewModels multiplataforma, fluxos reativos, integracao HTTP com a PokeAPI e persistencia local do time/favoritos.

## Arquitetura

O pacote base foi preservado em `com.example.pokedex_mkp` e o codigo comum foi organizado em:

- `data`: modelos da aplicacao, como `Pokemon`, `PokemonStat` e `TeamPokemon`.
- `remote`: cliente HTTP Ktor para consulta da PokeAPI.
- `local`: persistencia relacional do time/favoritos com Room KMP e SQLite.
- `repository`: camada que isola a UI das fontes de dados.
- `state`: estados `Loading`, `Success` e `Error`.
- `viewmodel`: ViewModels KMP baseadas em `lifecycle-viewmodel`.
- `ui`: telas Compose.

## ViewModel e StateFlow

As telas usam ViewModels compatíveis com Kotlin Multiplatform:

- `PokedexViewModel`: controla busca, carregamento inicial e paginacao.
- `PokemonDetailViewModel`: carrega detalhes reais e salva Pokemon com local de captura.
- `TeamViewModel`: expoe o time salvo localmente.

Os dados de tela sao expostos com `StateFlow` e consumidos no Compose com `collectAsStateWithLifecycle`.

## PokeAPI

A camada `remote` usa Ktor Client para buscar dados reais em tempo real:

- lista paginada em `https://pokeapi.co/api/v2/pokemon`;
- detalhes do Pokemon em `https://pokeapi.co/api/v2/pokemon/{id}`;
- descricao em `https://pokeapi.co/api/v2/pokemon-species/{id}`.

## Persistencia

O time/favoritos e salvo em banco de dados relacional local com Room KMP. A tabela `favorite_pokemon` armazena os dados do Pokemon favoritado e o campo obrigatorio `captureLocation`, preenchido na tela de detalhes como `Local de captura`.

A implementacao usa:

- `FavoritePokemonEntity`: entidade Room da tabela relacional.
- `FavoritePokemonDao`: consultas, contagem, upsert e remocao.
- `PokedexDatabase`: banco Room compartilhado no `commonMain`.
- Builders especificos por plataforma em `androidMain` e `iosMain`.
- `BundledSQLiteDriver`: driver SQLite recomendado para KMP.

## SearchBar

A tela da Pokedex possui campo de busca por nome. A busca e feita na camada de ViewModel/Repository, removendo a dependencia direta da UI com dados mockados.

## Paginacao

A listagem carrega os Pokemon progressivamente. O botao `Carregar mais` solicita novas paginas ao repository, que consulta a PokeAPI e atualiza o `StateFlow` da tela.

## Funcionalidades

- Lista de Pokemon em grid.
- Busca por nome.
- Paginacao progressiva.
- Tela de detalhes com dados reais da PokeAPI.
- Campo de local de captura.
- Salvamento local de favoritos/time.
- Visualizacao e remocao de Pokemon do time.
- Navegacao entre Home, Pokedex, Detalhes e Time.

## Tecnologias

- Kotlin Multiplatform (KMP)
- Compose Multiplatform
- Navigation Compose
- Lifecycle ViewModel
- StateFlow
- Ktor Client
- Kotlinx Serialization
- Coil
- Room KMP
- SQLite Bundled
- KSP

## Plataformas

- Android
- iOS
