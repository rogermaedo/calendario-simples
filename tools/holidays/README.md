# Ferramenta de manutenção dos feriados

Script Python independente do app, só com a biblioteca padrão (Python 3.10+). Ele consulta fontes oficiais, aponta mudanças, valida os dados e, **somente com aprovação humana explícita**, atualiza os arquivos embarcados no app.

Ele não tem API, servidor nem sincronização, e **não publica nada**: uma alteração nos dados só chega aos usuários por meio de uma nova versão do app, publicada manualmente na Play Store.

```
tools/holidays/
├── holidays.py          a ferramenta
├── data/                fonte canônica (editada por humanos)
│   ├── BR.json          feriados nacionais e pontos facultativos federais
│   ├── uf/<UF>.json     feriados estaduais (27 UFs)
│   └── mun/<IBGE>.json  feriados municipais (capitais)
├── sources.lock.json    impressão digital (sha256) de cada fonte oficial na última revisão
├── reports/             relatórios gerados por `review` e `apply`
└── tests/               testes (unittest)
```

Os arquivos gerados ficam em `app/src/main/assets/holidays/` (TSV compacto) e na segunda metade de `HOLIDAY_DATA_SOURCES.md`. Não os edite à mão.

## Comandos

Execute a partir da raiz do repositório:

| Comando | O que faz |
|---|---|
| `python tools/holidays/holidays.py validate` | Valida os dados: campos obrigatórios, regras de data, vigências, fontes, códigos IBGE e UFs. |
| `python tools/holidays/holidays.py diff` | Mostra as diferenças entre os dados canônicos e os embarcados no app. |
| `python tools/holidays/holidays.py apply` | Salva o diff em `reports/`, mostra-o e **pergunta** antes de gravar os assets e a documentação. |
| `python tools/holidays/holidays.py build --check` | Falha se os assets estiverem desatualizados (usado no CI). |
| `python tools/holidays/holidays.py docs [--check]` | Regenera, ou só verifica, a parte gerada de `HOLIDAY_DATA_SOURCES.md`. |
| `python tools/holidays/holidays.py check-sources [--update-lock]` | Baixa cada URL oficial citada, normaliza o texto e compara com `sources.lock.json`. Lista o que mudou ou ficou inacessível. |
| `python tools/holidays/holidays.py coverage` | Resumo: anos, UFs, municípios, portarias federais ausentes, pendências. |
| `python tools/holidays/holidays.py review` | Rotina mensal: cobertura, fontes e diff, com relatório em `reports/`. |
| `python tools/holidays/holidays.py mark-reviewed AAAA-MM-DD` | Registra (com confirmação) a data da revisão, exibida no app. |
| `python -m unittest discover -s tools/holidays/tests` | Testes da ferramenta. |

## Rotina de revisão

1. **Mensal, e obrigatoriamente no fim de dezembro**, quando sai a portaria federal de pontos facultativos do ano seguinte: execute `review`.
2. Leia cada fonte marcada como **ALTERADA** ou **inacessível** e as pendências listadas.
3. Edite `data/`. Cada item exige:
   - `source.citation` e `source.url` oficiais;
   - `law` resumida;
   - `verified` com a data em que você leu a fonte;
   - vigência (`from`/`to`) quando a regra mudar.

   Não apague regras antigas: encerre a vigência com `to`, para que anos passados continuem mostrando a lei da época.
4. Rode `validate`, depois `apply`, e revise o diff antes de aprovar.
5. Rode `mark-reviewed AAAA-MM-DD` e depois `apply` de novo, para levar a data ao app.
6. Rode `check-sources --update-lock`, que registra as versões lidas como revisadas.
7. Rode os testes do app (`./gradlew :app:check`), incremente `versionCode`/`versionName` e o `CHANGELOG.md`, e gere a nova versão **manualmente** (ver `docs/PUBLICACAO.md`).

## Formato dos dados

Cada feriado em `data/**/*.json`:

```json
{
  "name": "Revolução Constitucionalista de 1932",
  "kind": "feriado",
  "rule": "07-09",
  "from": 2021, "to": null,
  "law": "Lei estadual nº 9.497/1997",
  "note": "Data magna do Estado.",
  "source": {"citation": "…", "url": "https://…", "official": true},
  "verified": "2026-12-17"
}
```

- `kind` aceita `feriado`, `ponto_facultativo` ou `data_comemorativa`.
- `rule` aceita estes formatos:
  - `MM-DD` para data fixa;
  - `MM-DD>N` para o primeiro dia da semana ISO `N` (1 = segunda … 7 = domingo) em ou após a data;
  - `E±N` para dias a partir do Domingo de Páscoa;
  - `AAAA-MM-DD` para data única.
- `transfer` (opcional) aceita `AC-2126`, a regra de transferência do Acre. Ela é expandida em datas concretas para cada ano coberto.

Cada jurisdição tem ainda:

- `status`: `data` (com dados), `none` (sem feriados próprios) ou `unavailable`;
- `notes`;
- `unresolved`: itens **não incluídos** por falta de confirmação oficial.

O app informa discretamente quando a localidade não tem dados.
