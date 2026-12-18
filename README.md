# Calendário Simples

Um calendário de parede no celular: abrir, consultar datas e feriados, fechar.

Gratuito e sem anúncios. Não tem cadastro, rastreamento, internet nem permissões, e funciona totalmente offline.

Desenvolvido por **Maedodeam** · `br.com.maedodeam.calendariosimples` · Android 8.0+ (API 26)

## Funcionalidades

- **Mês:**
  - abre no mês atual com hoje destacado, e destaca domingos e feriados;
  - navega por gesto lateral ou botões, permite escolher mês e ano diretamente, e tem o botão "Hoje";
  - lista os feriados do mês; um toque mostra a classificação de cada um.
- **Ano:** 12 meses com feriados destacados e navegação por ano. Um toque no mês o abre.
- **Feriados do Brasil:**
  - nacionais e pontos facultativos federais;
  - estaduais das 27 UFs;
  - municipais das 26 capitais.

  Feriados oficiais, pontos facultativos e datas comemorativas aparecem diferenciados. Estado e município são escolhidos manualmente, e o app nunca usa a localização. As fontes oficiais estão em [HOLIDAY_DATA_SOURCES.md](HOLIDAY_DATA_SOURCES.md).
- **Ajustes:** tema claro, escuro ou do sistema; primeiro dia da semana (domingo ou segunda); exibir pontos facultativos; estado e município.
- **Sobre:** data da última atualização dos feriados, anos e localidades cobertos, privacidade.

## Documentação

| Documento | Conteúdo |
|---|---|
| [ARCHITECTURE.md](ARCHITECTURE.md) | Estrutura, decisões e dependências |
| [PERFORMANCE.md](PERFORMANCE.md) | Metas, metodologia e resultados medidos |
| [HOLIDAY_DATA_SOURCES.md](HOLIDAY_DATA_SOURCES.md) | Política de dados e fontes oficiais por jurisdição |
| [PRIVACY_POLICY.md](PRIVACY_POLICY.md) | Política de privacidade |
| [CHANGELOG.md](CHANGELOG.md) | Histórico de versões |
| [docs/PUBLICACAO.md](docs/PUBLICACAO.md) | Assinatura e publicação manual na Google Play |
| [tools/holidays/README.md](tools/holidays/README.md) | Ferramenta de manutenção dos feriados |

## Requisitos para desenvolver

- JDK 17
- Android SDK com a plataforma `android-37.1` (compileSdk) e build-tools 36+
- Python 3.10+ (somente para a ferramenta de feriados)

Crie um `local.properties` com `sdk.dir=…`, ou defina `ANDROID_HOME`.

## Comandos

APK de debug:

```powershell
.\gradlew :app:assembleDebug
```

Lint, testes unitários e verificação de que o manifesto final não tem permissões:

```powershell
.\gradlew :app:check
```

Testes instrumentados (emulador ou aparelho conectado):

```powershell
.\gradlew :app:connectedDebugAndroidTest
```

APK e AAB de release (assinados com a chave de debug se não houver `keystore.properties`):

```powershell
.\gradlew :app:assembleRelease :app:bundleRelease
```

Baseline Profile (aparelho ou emulador conectado):

```powershell
.\gradlew :app:generateBaselineProfile
```

Macrobenchmarks de abertura e de quadros (aparelho conectado):

```powershell
.\gradlew :benchmark:connectedBenchmarkReleaseAndroidTest
```

Dados de feriados (validação e testes da ferramenta):

```powershell
python tools/holidays/holidays.py validate
```

```powershell
python -m unittest discover -s tools/holidays/tests
```

Saídas:

- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`

## Integração contínua

`.github/workflows/ci.yml` roda a validação dos dados, os testes da ferramenta, o lint, os testes unitários, a verificação do manifesto e os builds release. **Não publica nada**: a publicação é manual (ver [docs/PUBLICACAO.md](docs/PUBLICACAO.md)).

## Licença

[MIT](LICENSE). Os dados de feriados vêm de atos oficiais (leis e decretos), listados em [HOLIDAY_DATA_SOURCES.md](HOLIDAY_DATA_SOURCES.md).
