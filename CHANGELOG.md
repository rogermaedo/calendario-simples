# Changelog

Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/). Versionamento semântico.

## [1.0.0] — não publicada

### Adicionado
- Visão mensal:
  - abre no mês atual e destaca hoje, domingos e feriados;
  - navegação por gesto e por botões, escolha direta de mês e ano, botão "Hoje";
  - lista dos feriados do mês; um toque mostra a classificação de cada um.
- Visão anual com os 12 meses, feriados destacados e navegação por ano. Um toque no mês abre esse mês.
- Feriados nacionais, pontos facultativos federais (portarias 2020–2026), feriados estaduais das 27 UFs e municipais das 26 capitais.
  - Cobertura: 2020–2035.
  - Datas móveis calculadas a partir da Páscoa.
  - Fontes oficiais registradas em `HOLIDAY_DATA_SOURCES.md`.
- Ajustes: tema claro/escuro/sistema; primeiro dia da semana; exibir pontos facultativos; estado e município, escolhidos manualmente.
- Tela "Sobre" com a data da última revisão dos feriados, os anos e as localidades cobertos.
- Ferramenta `tools/holidays` para revisão dos dados, com aprovação humana e sem publicação automática.

### Dados de feriados
- Última revisão: 2026-12-17.
