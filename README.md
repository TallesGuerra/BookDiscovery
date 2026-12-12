# Book Discovery

App Android para descobrir livros em português, montar uma biblioteca pessoal e acompanhar a leitura.
Os livros vêm da API aberta do [Open Library](https://openlibrary.org/developers/api).

[![Android CI](https://github.com/TallesGuerra/BookDiscovery/actions/workflows/android-ci.yml/badge.svg)](https://github.com/TallesGuerra/BookDiscovery/actions/workflows/android-ci.yml)
[![Release](https://img.shields.io/github/v/release/TallesGuerra/BookDiscovery?label=vers%C3%A3o)](https://github.com/TallesGuerra/BookDiscovery/releases/latest)

### [⬇️ Baixar o APK (versão mais recente)](https://github.com/TallesGuerra/BookDiscovery/releases/latest)

Funciona do Android 8.0 em diante.

## Telas

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.png" width="220" alt="Home"><br>Home</td>
    <td align="center"><img src="docs/screenshots/recommended.png" width="220" alt="Recomendados"><br>Recomendados</td>
    <td align="center"><img src="docs/screenshots/search.png" width="220" alt="Busca"><br>Busca</td>
    <td align="center"><img src="docs/screenshots/details.png" width="220" alt="Detalhes"><br>Detalhes</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/library.png" width="220" alt="Biblioteca"><br>Biblioteca</td>
    <td align="center"><img src="docs/screenshots/profile.png" width="220" alt="Perfil"><br>Perfil</td>
    <td align="center"><img src="docs/screenshots/home-light.png" width="220" alt="Home no tema claro"><br>Tema light</td>
    <td></td>
  </tr>
</table>

## Funcionalidades

- **Descobrir:** livros populares em português, recomendados a partir dos gêneros do seu perfil e 15 gêneros para explorar. As listas carregam mais livros conforme você rola.
- **Busca:** por título ou autor, com resultados paginados.
- **Detalhes:** capa, autor, descrição, assunto e número de páginas. Dá para adicionar ou remover o livro da biblioteca.
- **Biblioteca:** os livros ficam em Quero ler, Lendo ou Lido. Você atualiza a página em que está, e o app mostra o progresso ("50 de 322 páginas", 16%).
- **Perfil:** nome, estatísticas de leitura, gêneros preferidos e tema (Sistema, Claro ou Escuro).
- **Primeiro acesso:** apresentação rápida do app e pergunta como você quer ser chamado.
- **Sem internet:** um aviso aparece em qualquer tela, e a biblioteca continua funcionando.

Tudo fica salvo só no aparelho. O app não tem login nem servidor próprio.

## Como instalar o APK

1. No celular, abra o link **Baixar o APK** acima e baixe o arquivo `BookDiscovery-vX.Y.Z.apk`.
2. Abra o arquivo baixado.
3. Se o Android pedir, permita instalar apps dessa origem (o navegador ou o gerenciador de arquivos) e volte para concluir.
4. Toque em **Instalar**.

As versões novas instalam por cima da anterior, sem perder a biblioteca.

## Como rodar o projeto

**Requisitos:** Android Studio recente (o JDK já vem junto) e um celular ou emulador com Android 8.0 ou superior.

1. Clone o repositório:
   ```bash
   git clone https://github.com/TallesGuerra/BookDiscovery.git
   ```
2. Abra a pasta no Android Studio e espere o Gradle sincronizar.
3. Escolha o aparelho e clique em **Run**.

Pelo terminal:

```bash
./gradlew assembleDebug        # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # roda os testes
```

**Sem acesso à API?** Em `AppModules.kt`, troque `USE_MOCK_DATA` para `true`. O app passa a usar livros fixos de exemplo. Isso ajuda quando a rede bloqueia o `openlibrary.org`.

## Tecnologias

| Para quê | O que usamos |
|---|---|
| Linguagem e UI | Kotlin, Jetpack Compose e Material 3 |
| Navegação | Navigation Compose com rotas type-safe |
| Injeção de dependências | Koin |
| Rede | Retrofit, OkHttp e kotlinx.serialization |
| Imagens | Coil 3 |
| Dados locais | Room (biblioteca) e DataStore (perfil e configurações) |
| Testes | JUnit e kotlinx-coroutines-test |
| CI/CD | GitHub Actions |

## Arquitetura

Cada tela segue o mesmo padrão:

- **`Root`:** liga o ViewModel à tela.
- **`Screen`:** só desenha a partir do estado, por isso aparece no preview do Android Studio.
- **`ViewModel`:** guarda o estado (`UiState`) e recebe as ações da tela (`Action`).
- **Repositórios:** os ViewModels falam com eles, e só eles acessam a API, o Room e o DataStore.

```
app/src/main/java/com/bookdiscovery/
├── data/
│   ├── remote/      # API do Open Library (Retrofit) e DTOs
│   ├── local/       # banco da biblioteca (Room)
│   ├── model/       # modelos usados pelo app (Book, Genre...)
│   └── ...          # repositórios: livros, biblioteca, perfil, configurações, conexão
└── ui/
    ├── home/  search/  details/  booklist/  library/  profile/  onboarding/
    ├── components/  # componentes compartilhados (cards, avatar, aviso de sem conexão...)
    ├── navigation/  # rotas e bottom bar
    └── theme/       # cores, tipografia e tema
```

## Integração contínua e versões

- **Todo PR para a `main`:** o GitHub Actions compila o app e roda os testes. O merge só é liberado com o check verde e uma aprovação.
- **Nova versão:** criar uma tag que começa com `v`:
  ```bash
  git tag v1.0.0
  git push origin v1.0.0
  ```
  O workflow de Release roda os testes, gera o APK assinado e publica a versão na página de [Releases](https://github.com/TallesGuerra/BookDiscovery/releases), com o APK anexado.

## Time

| Quem | Parte do app |
|---|---|
| [Talles Guerra](https://github.com/TallesGuerra) | Tech lead: base do app, Home, navegação, onboarding, CI/CD |
| [Nicolas](https://github.com/nicolascruzperes) | Busca e Detalhes |
| [Henrique](https://github.com/RickNunesSouza) | Biblioteca |
| [Mércia](https://github.com/mmuniz18) | Perfil |

## Créditos

Dados e capas dos livros: [Open Library](https://openlibrary.org/), do Internet Archive.
