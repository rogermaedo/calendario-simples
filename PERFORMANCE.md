# Desempenho

Este documento registra somente números medidos. Nenhuma das metas de tempo foi verificada em aparelho físico até agora (ver "Pendências").

## Metas e situação

| Meta | Situação | Evidência |
|---|---|---|
| Download < 5 MB | **Atendida** | APK release 1,20 MB; download estimado 1,05 MB (`apkanalyzer apk download-size`) |
| Sem CPU ociosa / sem trabalho em segundo plano | **Atendida** | 0 tick de CPU do processo em 60 s com o app aberto e parado; nenhum alarme, job ou serviço registrado (`dumpsys`) |
| Baixo uso de memória | Medido | PSS total de 26,5 MB com o mês aberto: Java 5,0 MB, nativo 9,0 MB, código 2,3 MB |
| Carregar só os dados necessários | **Atendida** | Teste `EmbeddedDataTest.carregaSomenteOsArquivosNecessarios`: lê só `BR.tsv`, a UF e o município escolhidos |
| Não bloquear a thread principal | Por construção | Os feriados são lidos em `Dispatchers.IO`; a grade é desenhada antes de os dados chegarem |
| Abertura a frio < 300 ms | **Não atingida no emulador; não verificada em aparelho** | No mesmo emulador, até um app vazio leva 372 ms (ver abaixo) |
| Abertura morna < 150 ms | **Não atingida no emulador; não verificada em aparelho** | Ver tabelas |
| 60 FPS | **Inconclusivo** | Resultados do emulador variaram de P50 7,6 ms a 42,5 ms entre sessões com o mesmo código |

## Ambiente

Todas as medições abaixo vêm deste ambiente:

- **Host:** Intel Core i7-7700 (4 núcleos/8 threads), 32 GB, NVIDIA GTX 1070, Windows 11. Era uma máquina de uso pessoal, com outros programas abertos durante as medições (navegadores e mensageiros); não era dedicada.
- **Emulador:** Android 16 (API 36), imagem `default` x86_64, perfil Pixel 6a, 4 vCPUs, 4 GB, aceleração WHPX, modo avião ligado.
- **Build medido:** `benchmarkRelease` (R8, igual ao release) para o Macrobenchmark; release para `am start`.

**Ressalva importante:** neste emulador os tempos absolutos variaram de 2× a 4× entre sessões, conforme a carga do host, e numa delas o `system_server` do emulador reiniciou. Comparações só são confiáveis entre variantes medidas **intercaladas na mesma sessão**. Emulador não é aparelho de referência.

## Abertura a frio: comparação intercalada (mais confiável)

Método: `adb shell am start -W -S`, `TotalTime`, com o processo encerrado antes de cada abertura (cache de disco do sistema mantido). Foram 15 rodadas, cada uma abrindo as cinco variantes em sequência. Todos os pacotes foram compilados com `cmd package compile -f -m speed-profile`. O emulador acabara de iniciar, e a carga estava abaixo de 1.

| Variante | Mediana | Mín | Máx |
|---|---|---|---|
| Activity vazia em **Views** puro (sem dependências, 20 KB) | **372 ms** | 303 | 661 |
| Activity vazia em **Compose + Material 3** (sem o código do app) | **419 ms** | 360 | 697 |
| Calendário Simples: só tema + superfície vazia | 391 ms | 337 | 2.103 |
| **Calendário Simples completo** | **457 ms** | 391 | 527 |

Conclusões:

- O piso da plataforma neste emulador (372 ms) já está acima da meta de 300 ms.
- O app completo custa ~38 ms a mais que um app Compose vazio e ~85 ms a mais que uma Activity Views vazia.
- A diferença Views × Compose no piso é ~47 ms (~11%). Um app real em Views teria dependências (RecyclerView/ViewPager2/Material) e ficaria entre os dois. Ver a decisão em `ARCHITECTURE.md`.

## Macrobenchmark (`:benchmark`)

Método: `StartupTimingMetric` (`timeToInitialDisplayMs`), 15 iterações por modo. Nos modos com profile, o Baseline Profile é exigido (`BaselineProfileMode.Require`). Na abertura a frio, o Macrobenchmark também tenta esvaziar o cache de disco do sistema, o que exige root (disponível neste emulador `userdebug`). Essa é a explicação provável para os números a frio serem maiores que os de `am start`. Tentei confirmar isso diretamente, mas a medição foi inconclusiva por causa do ruído do host.

As três sessões abaixo usam o mesmo código.

| Modo (mediana, ms) | A: GPU por software (`swiftshader`) | B: GPU do host, 1ª sessão | C: GPU do host, após reiniciar o emulador |
|---|---|---|---|
| Frio, sem profile | 2.023 | 1.187 | 946 |
| Frio, com Baseline Profile | 1.697 | 927 | 923 |
| Morno, com Baseline Profile | 1.120 | 535 | 810 |
| Quente, com Baseline Profile | 322 | 198 | 267 |

Na sessão B, o Baseline Profile reduziu a abertura a frio em 22% (1.187 → 927 ms). Na sessão C, a redução foi de 2%, e a sessão teve um valor extremo de 19 s sem profile. A variação entre sessões é maior que o efeito medido.

### Quadros (`FrameTimingMetric`, 5 iterações)

| Jornada | Métrica | A | B | C |
|---|---|---|---|---|
| Troca de mês por gesto (×6 + rolagem) | `frameDurationCpuMs` P50 / P90 / P99 | 73,6 / 104,1 / 185,9 | **7,6 / 18,9 / 28,0** | 42,5 / 66,3 / 82,8 |
| | `frameOverrunMs` P50 / P90 | 72,5 / 131,5 | **−5,8 / 10,4** | 34,5 / 76,9 |
| Abrir visão anual, trocar ano, voltar | `frameDurationCpuMs` P50 / P90 | 97,4 / 274,7 | 8,6 / 100,0 | 60,9 / 91,4 |

Na sessão B, a troca de mês ficou dentro do orçamento de 16,7 ms na mediana (overrun negativo), mas com quadros acima dele no P90. Na sessão C, com o mesmo código, os quadros pioraram cerca de 5 vezes. Não é possível afirmar 60 FPS com estes dados.

## Tamanhos (release, `versionName` 1.0.0)

| Artefato | Tamanho |
|---|---|
| `app-release.apk` | 1.202.193 bytes (1,20 MB) |
| Download estimado do APK | 1.052.602 bytes (1,05 MB) |
| `app-release.aab` | 2.894.540 bytes (2,89 MB; a Play gera APKs por aparelho a partir dele) |
| Dados de feriados embarcados | ~93 KB (55 arquivos TSV) |

O APK contém `classes.dex`, `classes2.dex`, `resources.arsc`, os assets de feriados e o Baseline Profile (`assets/dexopt/baseline.prof`).

## O que já foi feito para desempenho

- **R8** com otimização e remoção de recursos; sem bibliotecas além de activity-compose, material3 e profileinstaller.
- **Baseline Profile e Startup Profile** gerados por `BaselineProfileGenerator`, cobrindo abertura, troca de mês e visão anual. Ficam em `app/src/release/generated/baselineProfiles/`.
- **Inicialização do EmojiCompat removida** do manifesto, pois o app não usa emojis.
- **Sem splash, animações de entrada ou carregamento bloqueante.** A grade aparece sem esperar os feriados.
- **Visão anual desenhada em `Canvas`** (12 nós em vez de ~500).
- **Abertura de mês e ano por botão** com `requestScrollToPage`, sem animação.

## Pendências

1. **Medir em aparelhos físicos**: um de entrada (por exemplo, 3–4 GB de RAM) e um intermediário. Use o mesmo módulo de benchmark:
   ```powershell
   .\gradlew :benchmark:connectedBenchmarkReleaseAndroidTest
   ```
   Só então será possível dizer se as metas de 300 ms, 150 ms e 60 FPS são atingidas.
2. Se a meta de abertura a frio não for atingida em aparelho, reavaliar Views para a tela do mês com a comparação intercalada acima, repetida no aparelho.
3. Depois de mudanças de interface, regenerar o Baseline Profile (`:app:generateBaselineProfile`).
