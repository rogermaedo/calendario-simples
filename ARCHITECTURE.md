# Arquitetura

Princípios: KISS e YAGNI. O melhor código para este app é o que não precisou ser escrito.

## Visão geral

```
app/                    único módulo do aplicativo
  src/main/kotlin/br/com/maedodeam/calendariosimples/
    calendar/           regras de calendário (funções puras, sem Android)
      CalendarMath.kt     grade do mês, dias da semana, "hoje", páginas do pager
      Easter.kt           Domingo de Páscoa (Meeus/Jones/Butcher)
    holidays/           regras e dados de feriados (puros, sem Android)
      Holiday.kt          modelos, DateRule (fixa, dia da semana em/após, Páscoa±N, data única)
      HolidayCalendar.kt  ocorrências por ano/mês, cache por ano
      HolidayFile.kt      leitor do formato TSV embarcado e do índice de localidades
      HolidayLoader.kt    lê somente BR + UF + município escolhidos
    settings/Preferences.kt  preferências (SharedPreferences)
    ui/                 Jetpack Compose (Material 3)
      CalendarApp.kt      pilha de telas, carregamento dos dados fora da thread principal
      MonthScreen.kt      mês, lista de feriados, rodapé, seletor de mês/ano
      YearScreen.kt       12 minimeses desenhados em Canvas
      SettingsScreen.kt, AboutScreen.kt, Common.kt, Theme.kt, Format.kt
    MainActivity.kt     única Activity
  src/main/assets/holidays/   dados gerados (BR.tsv, uf/*.tsv, mun/*.tsv, index.tsv)
benchmark/              Macrobenchmark e gerador do Baseline Profile (módulo de teste, não vai para o app)
tools/holidays/         ferramenta Python de manutenção dos dados (fora do app)
```

Cerca de 1.750 linhas de Kotlin no app.

## Decisões

| Decisão | Motivo |
|---|---|
| **Jetpack Compose + Material 3** | É a pilha pedida. Atende acessibilidade (semântica, escala de fonte) e tema claro/escuro com pouco código. O custo de inicialização foi medido (ver `PERFORMANCE.md`) e é mitigado com Baseline Profile e R8. |
| **Um módulo, três pacotes** | `calendar` e `holidays` não importam nada do Android e são testados na JVM. `ui` só desenha. Não há camadas de "domínio", "repositório" ou "use case": não haveria o que colocar nelas. |
| **Sem injeção de dependência** | As dependências são três objetos criados em `MainActivity` (loader, store, versão) e passados por parâmetro. |
| **Estado no Compose, sem ViewModel** | Não há trabalho assíncrono que precise sobreviver a recriações. As mudanças de configuração relevantes (rotação, tema, fonte) são tratadas sem recriar a Activity (`configChanges`). A navegação usa uma pilha em `rememberSaveable`. |
| **SharedPreferences em vez de DataStore** | São cinco valores. SharedPreferences é do sistema: zero dependência, leitura única na abertura e escrita assíncrona (`apply`). DataStore traria coroutines-flow e protobuf/preferences a mais sem ganho real aqui. |
| **Dados em TSV nos assets** | O formato é simples, diffável e lido por um parser de ~120 linhas de Kotlin, sem JSON nem bibliotecas. O total é ~93 KB, e na abertura só se lê o arquivo nacional mais os da UF e do município escolhidos, em `Dispatchers.IO`. |
| **Fonte canônica em JSON + ferramenta Python** | Os humanos editam JSON com fonte, vigência e data de verificação. A ferramenta valida e gera os TSV. O app nunca acessa a rede. |
| **Datas móveis calculadas** | A Páscoa é calculada por algoritmo, e Carnaval, Paixão e Corpus Christi são deslocamentos a partir dela. Funciona em qualquer ano de 1900 a 2199. Os feriados só são exibidos dentro da cobertura revisada (2020–2035). |
| **Navegação mensal com `HorizontalPager`** | Gesto nativo e acessível. As páginas cobrem 1900–2199, e os botões usam `requestScrollToPage` (sem animação que atrase). |
| **Visão anual em `Canvas`** | 12 meses × 42 células como composables seriam ~500 nós. Cada minimês é um único `Canvas` com `TextMeasurer`, com semântica própria ("Março de 2026, 2 feriados") para leitores de tela. |
| **"Hoje" reavaliado** | Em `onResume` e por um temporizador até a meia-noite, enquanto a tela está ativa. Mudanças de data, hora ou fuso do aparelho são refletidas sem broadcast receivers nem trabalho em segundo plano. |
| **Sem splash artificial** | O tema da janela usa as cores do app (claro/escuro). No Android 12+, `UiModeManager.setApplicationNightMode` faz a janela inicial já abrir no tema escolhido. |
| **Strings em pt-BR no código** | O app tem um único idioma. Nomes de meses e dias são constantes (sem depender do locale do aparelho). |

## Compose ou Views?

O requisito pede avaliar Android Views caso os benchmarks mostrem ganho significativo. Medi no mesmo emulador, intercalando as variantes (detalhes em `PERFORMANCE.md`). Mediana da abertura a frio:

| Variante | Mediana |
|---|---|
| Activity vazia em Views, sem dependências | 372 ms |
| Activity vazia em Compose + Material 3 | 419 ms |
| Calendário Simples completo (Compose) | 457 ms |

**Decisão: manter Compose**, por três motivos:

- **Ganho limitado.** O ganho máximo possível com Views é ~85 ms (~19%) contra uma Activity *vazia*. Um calendário real em Views precisaria de ViewPager2/RecyclerView e, para Material 3, de material-components, e ficaria entre os dois números.
- **Custo alto.** Reescrever duplicaria a interface, a acessibilidade e os testes de UI.
- **Meta inalcançável no emulador.** Nem a Activity vazia em Views atinge a meta de 300 ms neste emulador, então a troca não resolveria a meta aqui.

Esta decisão deve ser revista com medições em aparelho físico (pendência em `PERFORMANCE.md`). Se for preciso trocar, a mudança fica restrita ao pacote `ui`, porque `calendar` e `holidays` não dependem do Compose.

## Dependências

| Dependência | Uso | Justificativa |
|---|---|---|
| `androidx.activity:activity-compose` | `ComponentActivity`, `setContent`, `enableEdgeToEdge`, `BackHandler` | Ponte mínima entre Activity e Compose |
| `androidx.compose:compose-bom` + `material3` | Interface | Pilha pedida; o BOM fixa versões compatíveis |
| `androidx.profileinstaller` | Instala o Baseline Profile em aparelhos sem Play Store ou antes da otimização em nuvem | Necessário para o Baseline Profile valer desde a 1ª abertura |
| *(teste)* junit, androidx.test, compose ui-test | Testes unitários e instrumentados | Só em teste |
| *(módulo benchmark)* benchmark-macro-junit4, uiautomator | Macrobenchmark e geração do Baseline Profile | Não vai para o app |

O manifesto final não declara nenhuma permissão. Duas entradas vêm de bibliotecas e foram tratadas no manifesto do app:

- `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, da androidx.core: removida, porque o app não registra receivers.
- Inicializador do EmojiCompat: removido, porque não há uso de emoji e isso evita trabalho na abertura.

A task `verifyReleaseManifest`, parte de `check`, falha o build se alguma permissão aparecer.

## Fluxo de abertura

1. O sistema cria `MainActivity` com o tema da janela (sem splash próprio).
2. As preferências são lidas (`SharedPreferences`, alguns bytes) e o Compose desenha a grade do mês imediatamente, sem esperar pelos feriados.
3. Os feriados são carregados em `Dispatchers.IO` (`produceState`). Quando chegam, as cores e a lista são aplicadas. Nada bloqueia a thread principal.
4. Ao sair do app, nenhum trabalho fica agendado: sem serviços, alarmes, jobs ou notificações.
