# Fontes dos dados de feriados

Este documento descreve de onde vêm os feriados exibidos pelo Calendário Simples, como foram verificados e o que **não** foi incluído. A segunda metade (dados por jurisdição) é gerada a partir de `tools/holidays/data/`, a fonte canônica; não a edite à mão.

## Política

1. **Somente fontes oficiais verificáveis.** Uma data entra no app quando a data **e** a classificação estão confirmadas em documento oficial: lei, decreto, portaria publicada em diário oficial, ou calendário oficial de tribunal. Quando a única confirmação encontrada é uma fonte secundária, a tabela a marca como "(fonte secundária)".
2. **Nada é inventado.** Itens duvidosos não entram no app. Ficam registrados em "Não incluído / pendente de verificação" da respectiva jurisdição, para revisão futura.
3. **Classificação explícita.** Cada item é *feriado*, *ponto facultativo* ou *data comemorativa*, com abrangência nacional, estadual ou municipal. Pontos facultativos federais valem para a administração pública federal e dependem de portaria anual. Só entram anos com portaria publicada.
4. **Histórico preservado.** Cada regra tem vigência (`from`/`to`), de modo que cada ano exibe a lei em vigor naquele ano. Exemplos: Consciência Negra nacional só a partir de 2024 (Lei nº 14.759/2023); antecipações de 2020 em SP. Feriados excepcionais de um único ano são datas únicas, e a regra normal é suspensa naquele ano.
5. **Sem duplicidade.** Um feriado local que apenas repete, na mesma data, um feriado de esfera superior não é duplicado. Isso fica registrado nas notas.
6. **Datas móveis por algoritmo.** Carnaval, Sexta-feira Santa, Páscoa e Corpus Christi são calculados a partir do Domingo de Páscoa (algoritmo de Meeus/Jones/Butcher), no app e na ferramenta.
7. **Regras de transferência.** São modeladas quando a lei define regra objetiva:
   - SC e PE: primeiro domingo em ou após a data;
   - AC: Lei nº 2.126/2009, transferência para sexta-feira, expandida ano a ano pela ferramenta e conferida com o calendário oficial do TJAC 2026.

   Transferências decididas por decreto a cada ano (por exemplo, GO) não são modeladas, e isso fica registrado como pendência.
8. **Cobertura geográfica.**
   - Nacional: todos os feriados nacionais e pontos facultativos federais.
   - Estadual: as 27 UFs.
   - Municipal: as 26 capitais estaduais; Brasília não tem município (o DF tem só feriados distritais).

   Para outros municípios o app informa que não há dados.

## Como o app usa estes dados

- O app é totalmente offline. Os dados vão dentro do APK (`app/src/main/assets/holidays/*.tsv`, cerca de 93 KB) e só mudam com uma nova versão publicada manualmente na Play Store.
- Somente os arquivos necessários são lidos, fora da thread principal: o nacional, o da UF escolhida e o do município escolhido.
- A tela **Sobre** e o rodapé do mês mostram a data da última revisão, os anos contemplados e as localidades cobertas.

## Manutenção

Veja [tools/holidays/README.md](tools/holidays/README.md). Em resumo:

1. `review` mensal: lista fontes alteradas, portarias ausentes e pendências.
2. Edição humana em `tools/holidays/data/`.
3. `validate` e depois `apply`, que pede aprovação explícita e regenera os assets e este documento.
4. `mark-reviewed`.
5. Testes.
6. Publicação manual de nova versão.

Nada é publicado automaticamente.

## Limitações conhecidas

- **Datas fora da cobertura.** Anos fora de 2020–2035 não exibem feriados, e o app avisa.
- **Pontos facultativos federais.** A portaria de 2027 ainda não havia sido publicada em 17/12/2026. Até uma nova versão do app incluí-la, o app avisa que os pontos facultativos daquele ano ainda não foram publicados.
- **Fontes inacessíveis à ferramenta.** Na primeira leitura automatizada (17/12/2026), 98 das 107 URLs foram registradas em `tools/holidays/sources.lock.json`. As 9 restantes recusam acesso automatizado e precisam ser conferidas manualmente em cada revisão:
  - 5 páginas do planalto.gov.br, que encerra a conexão;
  - 4 de outros sites, que respondem HTTP 403.

  Entre elas estão as leis federais de feriados (Leis nº 662/1949, 10.607/2002, 6.802/1980, 9.093/1995 e 14.759/2023). Recomenda-se conferi-las manualmente no planalto.gov.br na primeira revisão.
- **Validade jurídica.** Leis estaduais e municipais podem ser alteradas ou declaradas inconstitucionais. Os itens com controvérsia conhecida estão nas pendências abaixo.

<!-- Daqui em diante: gerado por `python tools/holidays/holidays.py docs`. Não editar à mão. -->

## Dados por jurisdição

- Última revisão: **2026-12-17**
- Anos contemplados: **2020–2035**
- Pontos facultativos federais (portarias anuais): 2020, 2021, 2022, 2023, 2024, 2025, 2026

### Brasil

Arquivo: `data/BR.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 01/01 | Confraternização Universal | Feriado | — | Lei nº 662/1949 (red. Lei nº 10.607/2002) | [Lei nº 662, de 6 de abril de 1949, art. 1º, com redação dada pela Lei nº 10.607, de 19 de dezembro de 2002](https://www.planalto.gov.br/ccivil_03/leis/l0662.htm) | 2026-12-17 |
| 21/04 | Tiradentes | Feriado | — | Lei nº 662/1949 (red. Lei nº 10.607/2002) | [Lei nº 662/1949, art. 1º, com redação dada pela Lei nº 10.607/2002](https://www.planalto.gov.br/ccivil_03/leis/2002/l10607.htm) | 2026-12-17 |
| 01/05 | Dia Mundial do Trabalho | Feriado | — | Lei nº 662/1949 (red. Lei nº 10.607/2002) | [Lei nº 662/1949, art. 1º, com redação dada pela Lei nº 10.607/2002](https://www.planalto.gov.br/ccivil_03/leis/l0662.htm) | 2026-12-17 |
| 07/09 | Independência do Brasil | Feriado | — | Lei nº 662/1949 (red. Lei nº 10.607/2002) | [Lei nº 662/1949, art. 1º, com redação dada pela Lei nº 10.607/2002](https://www.planalto.gov.br/ccivil_03/leis/l0662.htm) | 2026-12-17 |
| 12/10 | Nossa Senhora Aparecida | Feriado | — | Lei nº 6.802/1980 | [Lei nº 6.802, de 30 de junho de 1980, art. 1º](https://www.planalto.gov.br/ccivil_03/leis/l6802.htm) | 2026-12-17 |
| 02/11 | Finados | Feriado | — | Lei nº 662/1949 (red. Lei nº 10.607/2002) | [Lei nº 662/1949, art. 1º, com redação dada pela Lei nº 10.607/2002](https://www.planalto.gov.br/ccivil_03/leis/l0662.htm) | 2026-12-17 |
| 15/11 | Proclamação da República | Feriado | — | Lei nº 662/1949 (red. Lei nº 10.607/2002) | [Lei nº 662/1949, art. 1º, com redação dada pela Lei nº 10.607/2002](https://www.planalto.gov.br/ccivil_03/leis/l0662.htm) | 2026-12-17 |
| 20/11 | Dia Nacional de Zumbi e da Consciência Negra | Feriado | 2024–… | Lei nº 14.759/2023 | [Lei nº 14.759, de 21 de dezembro de 2023, art. 1º](https://www.planalto.gov.br/ccivil_03/_ato2023-2026/2023/lei/l14759.htm) | 2026-12-17 |
| 25/12 | Natal | Feriado | — | Lei nº 662/1949 (red. Lei nº 10.607/2002) | [Lei nº 662/1949, art. 1º, com redação dada pela Lei nº 10.607/2002](https://www.planalto.gov.br/ccivil_03/leis/l0662.htm) | 2026-12-17 |
| Páscoa −2 dias | Paixão de Cristo — A Lei nº 9.093/1995 inclui a Sexta-feira da Paixão entre os feriados religiosos; as portarias federais a listam como feriado nacional. | Feriado | — | Lei nº 9.093/1995, art. 2º; portarias federais anuais | [Lei nº 9.093, de 12 de setembro de 1995, art. 2º; listada como feriado nacional nas portarias federais anuais (2020–2026)](https://www.planalto.gov.br/ccivil_03/leis/l9093.htm) | 2026-12-17 |
| 24/02/2020 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 679/2019, alterada pela Portaria ME nº 362/2020 | [Portaria nº 679, de 30 de dezembro de 2019 (Ministério da Economia), alterada pela Portaria nº 362, de 27 de outubro de 2020](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0002888483-ALPDF%2F2020) | 2026-12-17 |
| 25/02/2020 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 679/2019, alterada pela Portaria ME nº 362/2020 | [Portaria nº 679, de 30 de dezembro de 2019 (Ministério da Economia), alterada pela Portaria nº 362, de 27 de outubro de 2020](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0002888483-ALPDF%2F2020) | 2026-12-17 |
| 26/02/2020 | Quarta-feira de Cinzas — Até as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 679/2019, alterada pela Portaria ME nº 362/2020 | [Portaria nº 679, de 30 de dezembro de 2019 (Ministério da Economia), alterada pela Portaria nº 362, de 27 de outubro de 2020](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0002888483-ALPDF%2F2020) | 2026-12-17 |
| 11/06/2020 | Corpus Christi | Ponto facultativo | ano único | Portaria ME nº 679/2019, alterada pela Portaria ME nº 362/2020 | [Portaria nº 679, de 30 de dezembro de 2019 (Ministério da Economia), alterada pela Portaria nº 362, de 27 de outubro de 2020](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0002888483-ALPDF%2F2020) | 2026-12-17 |
| 30/10/2020 | Dia do Servidor Público — Comemoração transferida de 28/10 pela Portaria ME nº 362/2020. | Ponto facultativo | ano único | Portaria ME nº 679/2019, alterada pela Portaria ME nº 362/2020 | [Portaria nº 679, de 30 de dezembro de 2019 (Ministério da Economia), alterada pela Portaria nº 362, de 27 de outubro de 2020](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0002888483-ALPDF%2F2020) | 2026-12-17 |
| 24/12/2020 | Véspera de Natal — Após as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 679/2019, alterada pela Portaria ME nº 362/2020 | [Portaria nº 679, de 30 de dezembro de 2019 (Ministério da Economia), alterada pela Portaria nº 362, de 27 de outubro de 2020](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0002888483-ALPDF%2F2020) | 2026-12-17 |
| 31/12/2020 | Véspera de Ano Novo — Após as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 679/2019, alterada pela Portaria ME nº 362/2020 | [Portaria nº 679, de 30 de dezembro de 2019 (Ministério da Economia), alterada pela Portaria nº 362, de 27 de outubro de 2020](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0002888483-ALPDF%2F2020) | 2026-12-17 |
| 15/02/2021 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 16/02/2021 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 17/02/2021 | Quarta-feira de Cinzas — Até as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 01/04/2021 | Ponto facultativo — Incluído pela Portaria ME nº 3.776/2021. | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 03/06/2021 | Corpus Christi | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 04/06/2021 | Ponto facultativo — Incluído pela Portaria ME nº 6.146/2021. | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 11/10/2021 | Ponto facultativo — Incluído pela Portaria ME nº 11.923/2021. | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 01/11/2021 | Dia do Servidor Público — Comemoração do dia 28/10 transferida para 1º/11. | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 24/12/2021 | Véspera de Natal — Após as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 31/12/2021 | Véspera de Ano Novo — Após as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 430/2020 e alterações | [Portaria nº 430, de 30 de dezembro de 2020 (Ministério da Economia), alterada pelas Portarias ME nº 3.776/2021, nº 6.146/2021 e nº 11.923/2021](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0004413717-ALPDF%2F2021) | 2026-12-17 |
| 28/02/2022 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 01/03/2022 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 02/03/2022 | Quarta-feira de Cinzas — Até as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 22/04/2022 | Ponto facultativo — Incluído pela Portaria ME nº 3.413/2022. | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 16/06/2022 | Corpus Christi | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 17/06/2022 | Ponto facultativo — Incluído pela Portaria ME nº 5.407/2022. | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 28/10/2022 | Dia do Servidor Público | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 14/11/2022 | Ponto facultativo — Incluído pela Portaria ME nº 9.796/2022. | Ponto facultativo | ano único | Portaria ME nº 14.817/2021 e alterações | [Portaria ME nº 14.817, de 20 de dezembro de 2021, alterada pelas Portarias ME nº 3.413/2022, nº 5.407/2022 e nº 9.796/2022](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0006641745-ALPDF%2F2021) | 2026-12-17 |
| 20/02/2023 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 11.090/2022 e alterações | [Portaria ME nº 11.090, de 27 de dezembro de 2022, alterada pelas Portarias MGI nº 2.386/2023 e nº 6.142/2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0012165266-ALPDF%2F2022) | 2026-12-17 |
| 21/02/2023 | Carnaval | Ponto facultativo | ano único | Portaria ME nº 11.090/2022 e alterações | [Portaria ME nº 11.090, de 27 de dezembro de 2022, alterada pelas Portarias MGI nº 2.386/2023 e nº 6.142/2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0012165266-ALPDF%2F2022) | 2026-12-17 |
| 22/02/2023 | Quarta-feira de Cinzas — Até as 14 horas. | Ponto facultativo | ano único | Portaria ME nº 11.090/2022 e alterações | [Portaria ME nº 11.090, de 27 de dezembro de 2022, alterada pelas Portarias MGI nº 2.386/2023 e nº 6.142/2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0012165266-ALPDF%2F2022) | 2026-12-17 |
| 08/06/2023 | Corpus Christi | Ponto facultativo | ano único | Portaria ME nº 11.090/2022 e alterações | [Portaria ME nº 11.090, de 27 de dezembro de 2022, alterada pelas Portarias MGI nº 2.386/2023 e nº 6.142/2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0012165266-ALPDF%2F2022) | 2026-12-17 |
| 09/06/2023 | Ponto facultativo — Incluído pela Portaria MGI nº 2.386/2023. | Ponto facultativo | ano único | Portaria ME nº 11.090/2022 e alterações | [Portaria ME nº 11.090, de 27 de dezembro de 2022, alterada pelas Portarias MGI nº 2.386/2023 e nº 6.142/2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0012165266-ALPDF%2F2022) | 2026-12-17 |
| 13/10/2023 | Ponto facultativo — Incluído pela Portaria MGI nº 6.142/2023. | Ponto facultativo | ano único | Portaria ME nº 11.090/2022 e alterações | [Portaria ME nº 11.090, de 27 de dezembro de 2022, alterada pelas Portarias MGI nº 2.386/2023 e nº 6.142/2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0012165266-ALPDF%2F2022) | 2026-12-17 |
| 28/10/2023 | Dia do Servidor Público | Ponto facultativo | ano único | Portaria ME nº 11.090/2022 e alterações | [Portaria ME nº 11.090, de 27 de dezembro de 2022, alterada pelas Portarias MGI nº 2.386/2023 e nº 6.142/2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0012165266-ALPDF%2F2022) | 2026-12-17 |
| 12/02/2024 | Carnaval | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 13/02/2024 | Carnaval | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 14/02/2024 | Quarta-feira de Cinzas — Até as 14 horas. | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 30/05/2024 | Corpus Christi | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 31/05/2024 | Ponto facultativo | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 28/10/2024 | Dia do Servidor Público federal | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 24/12/2024 | Véspera de Natal — Após as 14 horas. | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 31/12/2024 | Véspera de Ano Novo — Após as 14 horas. | Ponto facultativo | ano único | Portaria MGI nº 8.617/2023 | [Portaria MGI nº 8.617, de 26 de dezembro de 2023](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0016284038-ALPDF%2F2023) | 2026-12-17 |
| 03/03/2025 | Carnaval | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 04/03/2025 | Carnaval | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 05/03/2025 | Quarta-feira de Cinzas — Até as 14 horas. | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 02/05/2025 | Ponto facultativo — Incluído pela Portaria MGI nº 3.197/2025; somente onde estado, DF ou município decretou ponto facultativo na mesma data. | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 19/06/2025 | Corpus Christi | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 20/06/2025 | Ponto facultativo | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 27/10/2025 | Dia do Servidor Público federal — Comemoração do dia 28/10 no dia 27. | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 24/12/2025 | Véspera de Natal — Após as 13 horas. | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 31/12/2025 | Véspera de Ano Novo — Após as 13 horas. | Ponto facultativo | ano único | Portaria MGI nº 9.783/2024 e alteração | [Portaria MGI nº 9.783, de 27 de dezembro de 2024, alterada pela Portaria MGI nº 3.197, de 28 de abril de 2025](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0021274305-ALPDF%2F2024) | 2026-12-17 |
| 16/02/2026 | Carnaval | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 17/02/2026 | Carnaval | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 18/02/2026 | Quarta-feira de Cinzas — Até as 14 horas. | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 20/04/2026 | Ponto facultativo | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 04/06/2026 | Corpus Christi | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 05/06/2026 | Ponto facultativo | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 30/10/2026 | Dia do Servidor Público federal — Comemoração do dia 28/10 transferida para 30/10 pela Portaria MGI nº 8.821/2026. | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 24/12/2026 | Véspera de Natal — Após as 13 horas. | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |
| 31/12/2026 | Véspera de Ano Novo — Após as 13 horas. | Ponto facultativo | ano único | Portaria MGI nº 11.460/2025 e alteração | [Portaria MGI nº 11.460, de 29 de dezembro de 2025, alterada pela Portaria MGI nº 8.821, de 26 de outubro de 2026](https://legis.sigepe.gov.br/sigepe-bgp-ws-legis/legis-service/download/?id=0026440285-ALPDF%2F2025) | 2026-12-17 |

Notas:

- Pontos facultativos federais valem para a administração pública federal e dependem de portaria anual do Ministério da Gestão e da Inovação em Serviços Públicos (antes, Ministério da Economia).
- Textos das portarias lidos nas cópias do DOU do Sigepe Legis (legis.sigepe.gov.br); o portal in.gov.br bloqueia acesso automatizado.
- Portaria de 2027 não publicada até 2026-12-17.

### Acre (AC)

Arquivo: `data/uf/AC.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 20/01 (sujeito a transferência: Lei estadual AC nº 2.126/2009) | Dia do Católico | Feriado | 2017–… | Lei estadual nº 3.137/2016 | [Lei estadual AC nº 3.137, de 28/06/2016](https://app.al.ac.leg.br/legisla-e/legislacao/visualizar/7141) | 2026-12-17 |
| 23/01 (sujeito a transferência: Lei estadual AC nº 2.126/2009) | Dia do Evangélico | Feriado | 2004–… | Lei estadual nº 1.538/2004 | [Lei estadual AC nº 1.538, de 29/01/2004](https://app.al.ac.leg.br/legisla-e/legislacao/visualizar/5497) | 2026-12-17 |
| 08/03 (sujeito a transferência: Lei estadual AC nº 2.126/2009) | Dia Internacional da Mulher | Feriado | 2002–… | Lei estadual nº 1.411/2001 | [Lei estadual AC nº 1.411, de 14/09/2001](https://app.al.ac.leg.br/legisla-e/legislacao/visualizar/5382) | 2026-12-17 |
| 15/06 | Aniversário do Acre (Data Magna) | Feriado | — | Lei estadual nº 14/1964 | [Lei estadual AC nº 14, de 02/09/1964](https://sapl.al.ac.leg.br/media/sapl/public/normajuridica/1964/14/14_texto_integral.pdf) | 2026-12-17 |
| 05/09 (sujeito a transferência: Lei estadual AC nº 2.126/2009) | Dia da Amazônia | Feriado | 1969–… | Lei estadual nº 243/1968 | [Lei estadual AC nº 243, de 04/12/1968, art. 2º](https://app.al.ac.leg.br/legisla-e/legislacao/visualizar/7592) | 2026-12-17 |
| 17/11 (sujeito a transferência: Lei estadual AC nº 2.126/2009) | Tratado de Petrópolis | Feriado | 1966–… | Lei estadual nº 57/1965 | [Lei estadual AC nº 57, de 14/12/1965](https://app.al.ac.leg.br/legisla-e/legislacao/visualizar/7943) | 2026-12-17 |

Notas:

- Lei estadual nº 2.126/2009 (red. Lei nº 2.247/2009, https://app.al.ac.leg.br/legisla-e/legislacao/visualizar/8517): feriados estaduais que caem de terça a quinta são comemorados na sexta-feira da mesma semana, exceto o aniversário do Estado; havendo mais de um na semana, ficam em dias consecutivos. A ferramenta expande essa regra em datas concretas por ano.

Não incluído / pendente de verificação:

- 06/08 (Revolução Acreana) é ponto facultativo por decreto anual; não incluído.

### Alagoas (AL)

Arquivo: `data/uf/AL.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 24/06 | São João | Feriado | — | Lei estadual nº 5.508/1993 | [Lei estadual AL nº 5.508, de 07/07/1993; Decreto estadual nº 106.093/2025](https://diario.imprensaoficial.al.gov.br/apinova/api/editions/downloadPdf/51246) | 2026-12-17 |
| 29/06 | São Pedro | Feriado | — | Lei estadual nº 5.509/1993 | [Lei estadual AL nº 5.509, de 07/07/1993; Decreto estadual nº 106.093/2025](https://diario.imprensaoficial.al.gov.br/apinova/api/editions/downloadPdf/51246) | 2026-12-17 |
| 16/09 | Emancipação Política de Alagoas | Feriado | — | Decreto estadual nº 106.093/2025 | [Decreto estadual AL nº 106.093, de 29/12/2025 (calendário de 2026)](https://diario.imprensaoficial.al.gov.br/apinova/api/editions/downloadPdf/51246) | 2026-12-17 |
| 20/11 | Zumbi dos Palmares — A partir de 2024 coincide com o feriado nacional. | Feriado | 1995–2023 | Lei estadual nº 5.724/1995 | [Lei estadual AL nº 5.724, de 01/08/1995, citada no Decreto estadual nº 106.093/2025](https://diario.imprensaoficial.al.gov.br/apinova/api/editions/downloadPdf/51246) | 2026-12-17 |
| 30/11 | Dia do Evangélico | Feriado | 2013–… | Lei estadual nº 7.530/2013 | [Lei estadual AL nº 7.530, de 08/08/2013; Decreto estadual nº 106.093/2025](https://diario.imprensaoficial.al.gov.br/apinova/api/editions/downloadPdf/51246) | 2026-12-17 |

Não incluído / pendente de verificação:

- Base legal do feriado de 16/09 não localizada (classificado como feriado estadual nos decretos anuais).
- Liminar do TRT-19 (fonte não aberta) indicaria que 24/06 e 29/06 não são feriado para a iniciativa privada.

### Amazonas (AM)

Arquivo: `data/uf/AM.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 05/09 | Elevação do Amazonas a Província (Data Magna) | Feriado | 1978–… | Lei estadual nº 25/1977 | [Lei estadual AM nº 25, de 21/12/1977; Portaria MPF/PR-AM nº 7/2026; Calendário Judicial TJAM 2026](https://www.tjam.jus.br/images/2026/CalendarioJudicial2026_alterado.pdf) | 2026-12-17 |
| 20/11 | Dia da Consciência Negra — A partir de 2024 coincide com o feriado nacional. | Feriado | 2010–2023 | Lei Promulgada estadual nº 84/2010 | [Lei Promulgada AM nº 84, de 08/07/2010](https://sapl.al.am.leg.br/media/sapl/public/normajuridica/2010/2873/2873_texto_integral.pdf) | 2026-12-17 |

### Amapá (AP)

Arquivo: `data/uf/AP.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 19/03 | São José — Padroeiro do Estado. | Feriado | 2002–… | Lei estadual nº 667/2002 | [Lei estadual AP nº 0667, de 16/04/2002](https://elegis.al.ap.leg.br/portal/legislacao/649) | 2026-12-17 |
| 15/05 | Dia de Cabralzinho | Feriado | 2018–… | Lei estadual nº 2.213/2017 | [Lei estadual AP nº 2.213, de 11/07/2017](https://elegis.al.ap.leg.br/portal/proposicao/45277/texto-integral) | 2026-12-17 |
| 13/09 | Criação do Território do Amapá (Data Magna) | Feriado | — | Constituição do Estado do Amapá, art. 355 | [Constituição do Estado do Amapá, art. 355](http://silegis.al.ap.leg.br/proposicaopdf/2CEatualizadaeconsolidadaateEC071comSumario.pdf) | 2026-12-17 |
| 20/11 | Dia Estadual da Consciência Negra — A partir de 2024 coincide com o feriado nacional. | Feriado | 2008–2023 | Lei estadual nº 1.169/2007 | [Lei estadual AP nº 1.169, de 27/12/2007](https://elegis.al.ap.leg.br/portal/legislacao/1029) | 2026-12-17 |

Não incluído / pendente de verificação:

- São Tiago (25/07): feriado declarado inconstitucional (ADI 4.820) e convertido em data comemorativa em 2019; não incluído.
- Feriados religiosos estaduais podem ser questionados pela tese da ADI 4.820; sem decisão contra estas leis.

### Bahia (BA)

Arquivo: `data/uf/BA.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 02/07 | Independência da Bahia | Feriado | — | Constituição do Estado da Bahia, art. 6º, § 3º | [Constituição do Estado da Bahia (1989), art. 6º, § 3º](https://www.tjba.jus.br/primeiravice/wp-content/uploads/2018/02/constituicaoestadualbahia.pdf) | 2026-12-17 |

### Ceará (CE)

Arquivo: `data/uf/CE.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 25/03 | Data Magna do Ceará — Abolição da escravatura no Ceará. | Feriado | 2012–… | Constituição do Estado do Ceará, art. 18, parágrafo único | [Constituição do Estado do Ceará, art. 18, parágrafo único (EC nº 73, de 01/12/2011)](https://portal.tjce.jus.br/uploads/2022/09/Constituicao_do_Estado_do_Ceara_Atualizada_ate_emenda_94_de_17_de_dezembro_de_2018.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- 19 de março (São José) é ponto facultativo estadual por decreto anual, não feriado estadual.

### Distrito Federal (DF)

Arquivo: `data/uf/DF.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 21/04 | Fundação de Brasília — Coincide com Tiradentes (feriado nacional). | Feriado | — | Lei distrital nº 72/1989, art. 1º, I | [Lei distrital nº 72, de 27/12/1989, art. 1º, I](https://www.sinj.df.gov.br/sinj/Norma/18459/Lei_72_1989.html) | 2026-12-17 |
| 30/11 | Dia do Evangélico | Feriado | — | Lei distrital nº 963/1995 | [Lei distrital nº 963, de 04/12/1995](https://www.sinj.df.gov.br/sinj/Norma/48922/Lei_963_1995.html) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi — Embora a lei o declare feriado, os decretos de 2023 a 2025 o trataram como ponto facultativo. | Feriado | 2026–… | Lei distrital nº 72/1989, art. 1º, parágrafo único | [Lei distrital nº 72/1989, art. 1º, parágrafo único; Decreto distrital nº 48.117/2025 (calendário de 2026)](https://www.sinj.df.gov.br/sinj/Norma/dd13897d3d894936940fbd58e2161541/Decreto_48117_30_12_2025.html) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional na mesma data (ex.: Sexta-feira da Paixão, Finados, 12 de outubro) não são duplicados.

Não incluído / pendente de verificação:

- Corpus Christi 2020–2025: decretos do GDF o trataram como ponto facultativo (2023 lido; 2024–2025 por resumo de busca). Não incluído nesses anos.

### Espírito Santo (ES)

Arquivo: `data/uf/ES.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| Páscoa +8 dias | Nossa Senhora da Penha (Data Magna) — Segunda-feira, oitavo dia após o Domingo de Páscoa. | Feriado | 2020–… | Lei estadual nº 11.010/2019 | [Lei estadual ES nº 11.010, de 03/07/2019](https://www3.al.es.gov.br/Arquivo/Documents/legislacao/html/LEI110102019.html) | 2026-12-17 |

### Goiás (GO)

Arquivo: `data/uf/GO.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 26/07 | Fundação da Cidade de Goiás — Sem expediente nas repartições estaduais (Estatuto do Servidor); não é feriado civil geral. Pode ser transferido por decreto (em 2026, para 20/07). | Ponto facultativo | — | Lei estadual nº 20.756/2020, art. 269, II, a | [Lei estadual GO nº 20.756/2020, art. 269, II, 'a' e § 1º](https://legisla.casacivil.go.gov.br/api/v2/pesquisa/legislacoes/100979/pdf) | 2026-12-17 |
| 24/10 | Pedra fundamental de Goiânia — Sem expediente nas repartições estaduais (Estatuto do Servidor); não é feriado civil geral. | Ponto facultativo | — | Lei estadual nº 20.756/2020, art. 269, II, b | [Lei estadual GO nº 20.756/2020, art. 269, II, 'b'](https://legisla.casacivil.go.gov.br/api/v2/pesquisa/legislacoes/100979/pdf) | 2026-12-17 |
| 28/10 | Dia do Servidor Público estadual — Sem expediente nas repartições estaduais (Estatuto do Servidor); não é feriado civil geral. Pode ser transferido por decreto (em 2026, para 30/10). | Ponto facultativo | — | Lei estadual nº 20.756/2020, art. 269, II, c | [Lei estadual GO nº 20.756/2020, art. 269, II, 'c' e § 1º](https://legisla.casacivil.go.gov.br/api/v2/pesquisa/legislacoes/100979/pdf) | 2026-12-17 |
| Páscoa −47 dias | Terça-feira de Carnaval — Sem expediente nas repartições estaduais (Estatuto do Servidor); não é feriado civil geral. | Ponto facultativo | …–2020 | Lei estadual nº 20.756/2020, art. 269 | [Lei estadual GO nº 20.756, de 28/01/2020, art. 269, caput (antes, Lei nº 10.460/1988, art. 346)](https://legisla.casacivil.go.gov.br/api/v2/pesquisa/legislacoes/100979/pdf) | 2026-12-17 |
| Páscoa −47 dias | Terça-feira de Carnaval — Sem expediente nas repartições estaduais (Estatuto do Servidor); não é feriado civil geral. | Ponto facultativo | 2022–… | Lei estadual nº 20.756/2020, art. 269 | [Lei estadual GO nº 20.756/2020, art. 269, caput; suspenso em 2021 pela Lei nº 20.967/2021](https://legisla.casacivil.go.gov.br/api/v2/pesquisa/legislacoes/100979/pdf) | 2026-12-17 |

Notas:

- Goiás não tem data magna instituída como feriado civil; as datas do Estatuto do Servidor valem para o serviço público estadual.

Não incluído / pendente de verificação:

- Dia do Professor (15/10): ponto facultativo só para professores em regência; não incluído.
- Transferências anuais por decreto (§ 1º do art. 269) não são modeladas; o app mostra a data-base com aviso.

### Maranhão (MA)

Arquivo: `data/uf/MA.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 28/07 | Adesão do Maranhão à Independência | Feriado | …–2019 | Lei estadual nº 2.457/1964 | [Lei estadual MA nº 2.457, de 02/10/1964 (data magna)](https://novogerenciador.tjma.jus.br/storage/portalweb/medida_provisoria_313_08_05_2020_26052020_1240.pdf) | 2026-12-17 |
| 28/07 | Adesão do Maranhão à Independência | Feriado | 2021–… | Lei estadual nº 2.457/1964 | [Lei estadual MA nº 2.457, de 02/10/1964 (data magna)](https://novogerenciador.tjma.jus.br/storage/portalweb/medida_provisoria_313_08_05_2020_26052020_1240.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi — Lei suspensa pelo TJMA entre 2022 e 2023; ADI julgada improcedente em 2024. | Feriado | 2024–… | Lei estadual nº 11.539/2021 | [Lei estadual MA nº 11.539/2021, validada pelo STF no ARE 1549615](https://noticias.stf.jus.br/postsnoticias/stf-valida-criacao-de-feriado-de-corpus-christi-no-estado-do-rio-de-janeiro/) | 2026-12-17 |
| 15/05/2020 | Adesão do Maranhão à Independência (antecipado) — Feriado de 28/07/2020 antecipado (pandemia). | Feriado | ano único | Medida Provisória estadual nº 313/2020 | [Medida Provisória estadual MA nº 313, de 08/05/2020, art. 1º](https://novogerenciador.tjma.jus.br/storage/portalweb/medida_provisoria_313_08_05_2020_26052020_1240.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- Corpus Christi estadual: sinais divergentes na observância de 2026 pelo governo estadual.

### Minas Gerais (MG)

Arquivo: `data/uf/MG.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 21/04 | Data Magna de Minas Gerais — Coincide com Tiradentes (feriado nacional). | Feriado | — | Constituição do Estado de MG, art. 256, I | [Constituição do Estado de Minas Gerais, art. 256, I (EC nº 89/2011)](https://www.almg.gov.br/legislacao-mineira/texto/CON/1989/1989/?cons=1) | 2026-12-17 |
| 16/07 | Dia de Minas — Não é feriado. | Data comemorativa | — | Constituição do Estado de MG, art. 256, II | [Constituição do Estado de Minas Gerais, art. 256, II](https://www.almg.gov.br/legislacao-mineira/texto/CON/1989/1989/?cons=1) | 2026-12-17 |
| 08/12 | Dia dos Gerais — Não é feriado estadual. | Data comemorativa | — | Constituição do Estado de MG, art. 256, III | [Constituição do Estado de Minas Gerais, art. 256, III (EC nº 89/2011)](https://www.almg.gov.br/legislacao-mineira/texto/CON/1989/1989/?cons=1) | 2026-12-17 |

### Mato Grosso do Sul (MS)

Arquivo: `data/uf/MS.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 11/10 | Criação do Estado | Feriado | — | Decretos estaduais anuais | [Decreto 'E' nº 46/2025 (calendário de 2026) e Decreto 'E' nº 2/2025 do Governo de Mato Grosso do Sul](https://agenciadenoticias.ms.gov.br/wp-content/uploads/2025/11/Lista-feriados.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- Número da lei estadual que institui o feriado de 11/10 não localizado (data confirmada nos decretos oficiais).

### Mato Grosso (MT)

Arquivo: `data/uf/MT.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 20/11 | Dia da Consciência Negra — A partir de 2024 coincide com o feriado nacional. | Feriado | …–2023 | Lei estadual nº 7.879/2002 | [Lei estadual MT nº 7.879, de 27/12/2002; Decreto estadual nº 631/2023 (calendário de 2024)](https://www.saude.mt.gov.br/storage/old/files/631-[30890-221223-SES-MT].pdf) | 2026-12-17 |

Notas:

- A partir de 2024 o 20 de novembro é feriado nacional; a lei estadual não é exibida em duplicidade.

### Pará (PA)

Arquivo: `data/uf/PA.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 15/08 | Adesão do Pará à Independência — Data magna do Estado. | Feriado | — | Lei estadual nº 5.999/1996 | [Lei estadual PA nº 5.999, de 10/09/1996, art. 1º](https://bancodeleis.alepa.pa.gov.br/arquivos/lei5999_1996_93239.pdf) | 2026-12-17 |

### Paraíba (PB)

Arquivo: `data/uf/PB.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 05/08 | Fundação do Estado (Data Magna) | Feriado | 2016–… | Lei estadual nº 10.601/2015 | [Lei estadual PB nº 10.601, de 16/12/2015 (DOE-PB de 17/12/2015), art. 1º](https://auniao.pb.gov.br/servicos/doe/2015/dezembro/diario-oficial-17-12-2015.pdf) | 2026-12-17 |

### Pernambuco (PE)

Arquivo: `data/uf/PE.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 1º(ª) domingo em ou após 01/03 | Data Magna de Pernambuco — Primeiro domingo de março. | Feriado | 2009–2017 | Lei estadual nº 13.386/2007 (red. Lei nº 13.835/2009) | [Lei estadual PE nº 13.386, de 24/12/2007, art. 1º, na redação da Lei nº 13.835/2009; revogada pela Lei nº 16.059/2017](https://legis.alepe.pe.gov.br/texto.aspx?id=3767) | 2026-12-17 |
| 06/03 | Revolução Pernambucana (Data Magna) | Feriado | 2018–… | Lei estadual nº 16.241/2017, art. 49 | [Lei estadual PE nº 16.059/2017, consolidada na Lei nº 16.241, de 14/12/2017, art. 49](https://legis.alepe.pe.gov.br/texto.aspx?id=34393) | 2026-12-17 |

### Piauí (PI)

Arquivo: `data/uf/PI.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 19/10 | Dia do Piauí | Feriado | — | Lei estadual nº 176/1937 | [Lei estadual PI nº 176, de 30/08/1937, c/c Lei federal nº 9.093/1995; Portaria TRE-PI nº 479/2025](https://www.tre-pi.jus.br/legislacao/portarias-normativas-tre-pi/portarias-2025/arquivos-2025/portaria-presidencia-tre-pi-no-479-2025/@@display-file/file/portaria-presidencia-tre-pi-no-479-de-13-de-outubo-2025.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- 13 de março (Batalha do Jenipapo): sem lei estadual localizada; não incluído.

### Paraná (PR)

Arquivo: `data/uf/PR.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 19/12 | Emancipação Política do Paraná — Não é feriado civil desde 2014; eventual ponto facultativo estadual é definido por decreto. | Data comemorativa | 2014–… | Lei estadual nº 18.384/2014 | [Lei Estadual PR nº 18.384, de 17/12/2014, arts. 1º a 3º](https://www.legislacao.pr.gov.br/legislacao/pesquisarAto.do?action=exibir&codAto=134573&indice=1&totalRegistros=1) | 2026-12-17 |
| 19/12 | Emancipação Política do Paraná (feriado revogado) | Feriado | …–2013 | Lei estadual nº 4.658/1962 (revogada em 2014) | [Lei Estadual PR nº 4.658, de 18/12/1962; revogada pela Lei nº 18.384, de 17/12/2014](https://www.legislacao.pr.gov.br/legislacao/pesquisarAto.do?action=exibir&codAto=12494&indice=1&totalRegistros=1) | 2026-12-17 |

Notas:

- O Paraná não possui feriado estadual em vigor.

### Rio de Janeiro (RJ)

Arquivo: `data/uf/RJ.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 15/03 | Dia da Fusão (Dia do Estado do Rio de Janeiro) — Não é feriado. | Data comemorativa | — | Lei estadual nº 4.308/2004 | [Lei estadual RJ nº 4.308, de 07/04/2004 (red. Lei nº 4.522/2005)](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/8484c8754930dfc983256e77005c674b?OpenDocument) | 2026-12-17 |
| 23/04 | Dia de São Jorge | Feriado | …–2020 | Lei estadual nº 5.198/2008 | [Lei estadual RJ nº 5.198, de 05/03/2008](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/1baf90ca125ff96f8325740a00776600?OpenDocument) | 2026-12-17 |
| 23/04 | Dia de São Jorge | Feriado | 2022–… | Lei estadual nº 5.198/2008 | [Lei estadual RJ nº 5.198, de 05/03/2008](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/1baf90ca125ff96f8325740a00776600?OpenDocument) | 2026-12-17 |
| 20/11 | Dia de Zumbi dos Palmares — A partir de 2024 coincide com o feriado nacional. | Feriado | …–2023 | Lei estadual nº 4.007/2002 | [Lei estadual RJ nº 4.007, de 11/11/2002](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/80a541c3a5a9d63183256c7d0057bf25?OpenDocument) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | 2026–… | Lei estadual nº 11.002/2025 | [Lei estadual RJ nº 11.002, de 22/10/2025; constitucionalidade confirmada na ADI 7898](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/46837e4d22b01f3503258d2c0048abda?OpenDocument) | 2026-12-17 |
| Páscoa −47 dias | Carnaval — Terça-feira de Carnaval. ADI 4131 pendente no STF. | Feriado | — | Lei estadual nº 5.243/2008 | [Lei estadual RJ nº 5.243, de 14/05/2008](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/063f7c027766eab48325744a007a4ab0?OpenDocument) | 2026-12-17 |
| 26/03/2021 | Feriado estadual (COVID-19) — Medida de enfrentamento à COVID-19; não se aplicou a serviços essenciais. | Feriado | ano único | Lei estadual nº 9.224/2021 | [Lei estadual RJ nº 9.224, de 24/03/2021](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/2a28f8e0d1ecdd8e032586b50067bcb7?OpenDocument) | 2026-12-17 |
| 29/03/2021 | Tiradentes (antecipado no estado) — Medida de enfrentamento à COVID-19; não se aplicou a serviços essenciais. | Feriado | ano único | Lei estadual nº 9.224/2021 | [Lei estadual RJ nº 9.224, de 24/03/2021](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/2a28f8e0d1ecdd8e032586b50067bcb7?OpenDocument) | 2026-12-17 |
| 30/03/2021 | Dia de São Jorge (antecipado) — Medida de enfrentamento à COVID-19; não se aplicou a serviços essenciais. | Feriado | ano único | Lei estadual nº 9.224/2021 | [Lei estadual RJ nº 9.224, de 24/03/2021](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/2a28f8e0d1ecdd8e032586b50067bcb7?OpenDocument) | 2026-12-17 |
| 31/03/2021 | Feriado estadual (COVID-19) — Medida de enfrentamento à COVID-19; não se aplicou a serviços essenciais. | Feriado | ano único | Lei estadual nº 9.224/2021 | [Lei estadual RJ nº 9.224, de 24/03/2021](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/2a28f8e0d1ecdd8e032586b50067bcb7?OpenDocument) | 2026-12-17 |
| 01/04/2021 | Feriado estadual (COVID-19) — Medida de enfrentamento à COVID-19; não se aplicou a serviços essenciais. | Feriado | ano único | Lei estadual nº 9.224/2021 | [Lei estadual RJ nº 9.224, de 24/03/2021](http://alerjln1.alerj.rj.gov.br/contlei.nsf/c8aa0900025feef6032564ec0060dfff/2a28f8e0d1ecdd8e032586b50067bcb7?OpenDocument) | 2026-12-17 |

Não incluído / pendente de verificação:

- Leis 8.174/2018 (Dia das Mães) e 8.217/2018 (Cinzas p/ bancários): declaradas inconstitucionais pelo STF segundo fontes secundárias; excluídas.
- ADI 4131 (Carnaval) sem resultado verificado.

### Rio Grande do Norte (RN)

Arquivo: `data/uf/RN.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 03/10 | Mártires de Cunhaú e Uruaçu | Feriado | 2007–… | Lei estadual nº 8.913/2006 | [Lei estadual RN nº 8.913, de 06/12/2006, art. 1º; Portaria Conjunta TJRN nº 66/2023](https://atos.tjrn.jus.br/files/original14120020240111659ff730308e7.pdf) | 2026-12-17 |

### Rondônia (RO)

Arquivo: `data/uf/RO.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 04/01 | Criação do Estado de Rondônia (Data Magna) | Feriado | 2011–2023 | Lei estadual nº 2.291/2010 | [Lei estadual RO nº 2.291, de 22/04/2010](https://sapl.al.ro.leg.br/media/sapl/public/normajuridica/2010/4958/4958_texto_integral.pdf) | 2026-12-17 |
| 04/01 | Criação do Estado de Rondônia (Data Magna) | Feriado | 2025–… | Lei estadual nº 2.291/2010 | [Lei estadual RO nº 2.291, de 22/04/2010; Decreto estadual nº 31.210/2026](https://sapl.al.ro.leg.br/media/sapl/public/normajuridica/2010/4958/4958_texto_integral.pdf) | 2026-12-17 |
| 18/06 | Dia do Evangélico | Feriado | 2002–2020 | Lei estadual nº 1.026/2001 | [Lei estadual RO nº 1.026, de 20/12/2001; declarada inconstitucional na ADI 3940 (DJe 03/07/2020)](https://sapl.al.ro.leg.br/media/sapl/public/normajuridica/2001/3003/3003_texto_integral.pdf) | 2026-12-17 |
| 02/01/2024 | Criação do Estado de Rondônia (transferido) — Feriado de 04/01/2024 transferido para 02/01/2024. | Feriado | ano único | Decreto estadual (transferência) | [Decreto municipal de Porto Velho nº 19.604/2023 (feriado estadual transferido de 04/01/2024)](https://sapl.al.ro.leg.br/media/sapl/public/normajuridica/2010/4958/4958_texto_integral.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- 2022: transferência de 04/01 para 03/01 vista apenas em fonte secundária.
- Dia do Comerciário (segunda de Carnaval, 2007–2016): natureza ambígua; fora da cobertura.

### Roraima (RR)

Arquivo: `data/uf/RR.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 05/10 | Aniversário de Roraima (Data Magna) | Feriado | 1992–… | Constituição do Estado de Roraima, art. 9º | [Constituição do Estado de Roraima (1991), art. 9º](https://sapl.al.rr.leg.br/media/sapl/public/normajuridica/1991/3912/constituicao_estadual_do_estado_de_roraima.pdf) | 2026-12-17 |

### Rio Grande do Sul (RS)

Arquivo: `data/uf/RS.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 20/09 | Revolução Farroupilha (Data Magna) | Feriado | — | Constituição do Estado do RS, art. 6º, parágrafo único | [Constituição do Estado do Rio Grande do Sul, art. 6º, parágrafo único (EC nº 11/1995); Lei federal nº 9.093/1995, art. 1º, II; Decreto RS nº 55.744/2021](https://estado.rs.gov.br/upload/arquivos/decreto-55744-28jan2021.pdf) | 2026-12-17 |

### Santa Catarina (SC)

Arquivo: `data/uf/SC.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 1º(ª) domingo em ou após 11/08 | Dia de Santa Catarina (Data Magna) — Data-base 11 de agosto; quando cai em dia útil, o feriado é transferido para o domingo seguinte. | Feriado | — | Lei estadual nº 10.306/1996 (red. Leis nº 12.906/2004 e 13.408/2005); Lei nº 18.531/2022 | [Lei SC nº 10.306/1996, com redação das Leis nº 12.906/2004 e nº 13.408/2005; consolidada no Anexo Único da Lei nº 18.531, de 05/12/2022](http://leis.alesc.sc.gov.br/html/2022/18531_2022_lei.html) | 2026-12-17 |

Não incluído / pendente de verificação:

- Dia de Santa Catarina de Alexandria (25/11): a lei consolidada menciona 'feriado' transferido para domingo, mas os decretos anuais não o tratam como feriado e o PL 0023/2026 propõe instituí-lo; não incluído.
- Regra quando 11/08 cai em sábado: lei fala em 'dia útil'; o Decreto 1.460/2018 (visto em fonte secundária) transferiu para o domingo. O app usa o primeiro domingo em ou após 11/08.

### Sergipe (SE)

Arquivo: `data/uf/SE.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 08/07 | Emancipação Política de Sergipe | Feriado | — | Constituição do Estado de Sergipe, art. 269 | [Constituição do Estado de Sergipe, art. 269 (redação da EC nº 20, de 31/05/2000)](https://www.emdagro.se.gov.br/wp-content/uploads/2020/05/Constitui%C3%A7%C3%A3o-do-Estado-de-Sergipe-atualizada-at%C3%A9-2019.pdf) | 2026-12-17 |

### São Paulo (SP)

Arquivo: `data/uf/SP.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 09/07 | Revolução Constitucionalista de 1932 — Data magna do Estado. | Feriado | …–2019 | Lei estadual nº 9.497/1997 | [Lei estadual SP nº 9.497, de 05/03/1997](https://www.al.sp.gov.br/repositorio/legislacao/lei/1997/compilacao-lei-9497-05.03.1997.html) | 2026-12-17 |
| 09/07 | Revolução Constitucionalista de 1932 — Data magna do Estado. | Feriado | 2021–… | Lei estadual nº 9.497/1997 | [Lei estadual SP nº 9.497, de 05/03/1997](https://www.al.sp.gov.br/repositorio/legislacao/lei/1997/compilacao-lei-9497-05.03.1997.html) | 2026-12-17 |
| 20/11 | Dia Estadual da Consciência Negra — A partir de 2024 coincide com o feriado nacional. | Feriado | 2023–2023 | Lei estadual nº 17.746/2023 | [Lei estadual SP nº 17.746, de 12/09/2023](https://www.al.sp.gov.br/repositorio/legislacao/lei/2023/lei-17746-12.09.2023.html) | 2026-12-17 |
| 25/05/2020 | Revolução Constitucionalista de 1932 (antecipado) — Feriado de 9 de julho de 2020 antecipado (pandemia). | Feriado | ano único | Lei estadual nº 17.264/2020 | [Lei estadual SP nº 17.264, de 22/05/2020](https://www.al.sp.gov.br/repositorio/legislacao/lei/1997/compilacao-lei-9497-05.03.1997.html) | 2026-12-17 |

### Tocantins (TO)

Arquivo: `data/uf/TO.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 18/03 | Autonomia do Tocantins (feriado até 2008) | Feriado | 1998–2008 | Lei estadual nº 960/1998 | [Lei estadual TO nº 960, de 17/03/1998; deixou de ser feriado pela Lei nº 2.013/2009](https://al.to.leg.br/arquivo/15724) | 2026-12-17 |
| 15/08 | Senhor do Bonfim | Feriado | 2025–… | Lei estadual nº 4.509/2024 | [Lei estadual TO nº 4.509, de 25/09/2024](https://al.to.leg.br/arquivo/71668) | 2026-12-17 |
| 08/09 | Nossa Senhora da Natividade — Padroeira do Estado. | Feriado | 1994–… | Lei estadual nº 627/1993 | [Lei estadual TO nº 627, de 28/12/1993](https://al.to.leg.br/arquivo/6883) | 2026-12-17 |
| 05/10 | Criação do Estado do Tocantins — Data magna do Estado. | Feriado | 1989–2025 | Lei estadual nº 098/1989 | [Lei estadual TO nº 098, de 17/11/1989](https://al.to.leg.br/arquivo/6358) | 2026-12-17 |
| 05/10 | Criação do Estado do Tocantins — Data magna do Estado. | Feriado | 2027–… | Lei estadual nº 098/1989 | [Lei estadual TO nº 098, de 17/11/1989](https://al.to.leg.br/arquivo/6358) | 2026-12-17 |
| 09/10/2026 | Criação do Estado do Tocantins (transferido) — Feriado de 05/10/2026 transferido para 09/10/2026. | Feriado | ano único | Decreto estadual nº 7.238/2026 | [Decreto estadual TO nº 7.238/2026 (Lei nº 1.088/1999), citado no Decreto municipal de Palmas nº 2.993/2026](https://legislativo.palmas.to.gov.br/media/leis/decreto-2.993-2026-09-28-29-9-2026-16-14-9.pdf) | 2026-12-17 |

### Rio Branco (AC)

Arquivo: `data/mun/1200401.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 28/12 | Aniversário de Rio Branco | Feriado | 2006–… | Lei municipal nº 1.557/2005 (red. Lei nº 1.609/2006) | [Lei municipal de Rio Branco nº 1.557, de 05/12/2005, art. 1º, parágrafo único (Lei nº 1.609/2006)](https://sapl.riobranco.ac.leg.br/media/sapl/public/normajuridica/2006/106/1609.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

Não incluído / pendente de verificação:

- 8 de março municipal (Lei 1.156/1994) coincide com o feriado estadual; não duplicado.
- Não localizada lei municipal de feriados religiosos.

### Maceió (AL)

Arquivo: `data/mun/2704302.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 27/08 | Nossa Senhora dos Prazeres — Padroeira de Maceió. | Feriado | — | Lei municipal nº 1.391/1967 | [Lei municipal de Maceió nº 1.391, de 16/05/1967, conforme Portaria JFAL nº 199/2025](https://www.jfal.jus.br/noticias/6685/Portaria%20n.%20199-2025-feriados-2026.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional na mesma data (ex.: Sexta-feira da Paixão, Finados, 12 de outubro) não são duplicados.

Não incluído / pendente de verificação:

- Corpus Christi, 29/06 (Marechal Floriano) e 08/12 constam do Decreto municipal 10.234/2025 apenas em transcrição secundária; não incluídos.

### Manaus (AM)

Arquivo: `data/mun/1302603.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 24/10 | Aniversário de Manaus | Feriado | — | Lei Orgânica do Município, art. 437, II | [Lei Orgânica do Município de Manaus, art. 437, II](https://sapl.cmm.am.gov.br/media/sapl/public/normajuridica/2005/6591/loman_atualizada_ate_emenda_122_19a_leg.pdf) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição — Padroeira de Manaus. | Feriado | 1999–… | Lei municipal nº 496/1999 | [Lei municipal de Manaus nº 496, de 05/10/1999](https://sapl.cmm.am.gov.br/media/sapl/public/normajuridica/1999/3932/lei_n_496_de_05_out_1999.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | 2006–… | Lei municipal nº 970/2006 | [Lei municipal de Manaus nº 970, de 11/05/2006](https://sapl.cmm.am.gov.br/media/sapl/public/normajuridica/2006/4308/lei_n_970_de_11_mai_2006.pdf) | 2026-12-17 |
| Páscoa −46 dias | Quarta-feira de Cinzas — Feriado até as 12 horas. | Feriado | 1999–… | Lei municipal nº 448/1998 | [Lei municipal de Manaus nº 448/1998, art. 1º, parágrafo único; Lei nº 2.718/2020](https://sapl.cmm.am.gov.br/media/sapl/public/normajuridica/1998/3871/lei_n_448_de_11_nov_1998.pdf) | 2026-12-17 |
| Páscoa −47 dias | Carnaval — Terça-feira de Carnaval. | Feriado | 1999–… | Lei municipal nº 448/1998 | [Lei municipal de Manaus nº 448, de 11/11/1998, art. 1º](https://sapl.cmm.am.gov.br/media/sapl/public/normajuridica/1998/3871/lei_n_448_de_11_nov_1998.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

Não incluído / pendente de verificação:

- 2020–2021: leis autorizaram suspender feriados municipais (Covid); efeitos concretos não verificados.

### Macapá (AP)

Arquivo: `data/mun/1600303.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 04/02 | Aniversário de Macapá | Feriado | — | Lei municipal | [Portaria SJAP-Diref nº 2/2025 (Justiça Federal no Amapá) e Prefeitura de Macapá](https://trf1.jus.br/sjap/conteudo/SEI_22055239_Portaria_SJAP_Diref_2.pdf) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição | Feriado | — | Lei municipal nº 128/1980 | [Lei municipal de Macapá nº 128/1980, citada pela Prefeitura](https://agencia.macapa.ap.gov.br/wp-json/wp/v2/posts?slug=prefeitura-decreta-feriado-de-nossa-senhora-da-conceicao-nesta-segunda-feira-8-veja-como-funcionara-o-atendimento-publico&_fields=date,link,content) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal | [Prefeitura de Macapá — feriado municipal de Corpus Christi](https://agencia.macapa.ap.gov.br/wp-json/wp/v2/posts?slug=confira-o-que-abre-e-fecha-na-prefeitura-de-macapa-no-feriado-de-corpus-christi&_fields=date,link,content) | 2026-12-17 |

Não incluído / pendente de verificação:

- Textos das leis municipais não consultados (portal da Câmara inacessível).
- Dia do Evangélico e terça de Carnaval: decretos anuais, sem lei municipal; não incluídos.

### Salvador (BA)

Arquivo: `data/mun/2927408.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 24/06 | São João | Feriado | — | Lei municipal | [Decreto Judiciário TJBA nº 951/2024 (feriados municipais instituídos em lei)](https://www.tjba.jus.br/portal/wp-content/uploads/2024/12/decreto-judiciario-n.-951-2024.pdf) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição da Praia | Feriado | — | Lei municipal | [Decreto Judiciário TJBA nº 951/2024 (feriados municipais instituídos em lei)](https://www.tjba.jus.br/portal/wp-content/uploads/2024/12/decreto-judiciario-n.-951-2024.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional na mesma data (ex.: Sexta-feira da Paixão, Finados, 12 de outubro) não são duplicados.

Não incluído / pendente de verificação:

- Não confirmado se Corpus Christi é feriado municipal em Salvador; não incluído.

### Fortaleza (CE)

Arquivo: `data/mun/2304400.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 19/03 | São José | Feriado | 2004–… | Lei municipal nº 8.796/2003 | [Lei municipal de Fortaleza nº 8.796, de 09/12/2003, art. 1º](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2003/3331/3331_texto_integral.pdf) | 2026-12-17 |
| 13/04 | Aniversário de Fortaleza — Data cívica; não é feriado (exceto em 2026). | Data comemorativa | 1994–… | Lei municipal nº 7.535/1994 | [Lei municipal de Fortaleza nº 7.535, de 16/06/1994 (citada na Lei nº 11.649/2026)](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2026/14390/lei_no_11.649_de_08_de_abril_de_2026_-_rfpl_0185-2026.pdf) | 2026-12-17 |
| 15/08 | Nossa Senhora da Assunção — Padroeira de Fortaleza. | Feriado | 2004–2019 | Lei municipal nº 8.796/2003 | [Lei municipal de Fortaleza nº 8.796, de 09/12/2003, art. 1º](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2003/3331/3331_texto_integral.pdf) | 2026-12-17 |
| 15/08 | Nossa Senhora da Assunção — Padroeira de Fortaleza. | Feriado | 2021–… | Lei municipal nº 8.796/2003 | [Lei municipal de Fortaleza nº 8.796, de 09/12/2003, art. 1º](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2003/3331/3331_texto_integral.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | 2004–2019 | Lei municipal nº 8.796/2003 | [Lei municipal de Fortaleza nº 8.796, de 09/12/2003, art. 1º](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2003/3331/3331_texto_integral.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | 2021–… | Lei municipal nº 8.796/2003 | [Lei municipal de Fortaleza nº 8.796, de 09/12/2003, art. 1º](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2003/3331/3331_texto_integral.pdf) | 2026-12-17 |
| 27/05/2020 | Nossa Senhora da Assunção (antecipado) — Feriado de 15/08/2020 antecipado (pandemia). | Feriado | ano único | Lei municipal nº 11.005/2020 | [Lei municipal de Fortaleza nº 11.005, de 26/05/2020](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2020/12958/lei_no_11005.pdf) | 2026-12-17 |
| 28/05/2020 | Corpus Christi (antecipado) — Feriado de Corpus Christi de 2020 antecipado (pandemia). | Feriado | ano único | Lei municipal nº 11.005/2020 | [Lei municipal de Fortaleza nº 11.005, de 26/05/2020](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2020/12958/lei_no_11005.pdf) | 2026-12-17 |
| 13/04/2026 | Tricentenário de Fortaleza — Feriado excepcional, somente em 2026. | Feriado | ano único | Lei municipal nº 11.649/2026 | [Lei municipal de Fortaleza nº 11.649, de 08/04/2026](https://sapl.fortaleza.ce.leg.br/media/sapl/public/normajuridica/2026/14390/lei_no_11.649_de_08_de_abril_de_2026_-_rfpl_0185-2026.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

Não incluído / pendente de verificação:

- Leis de 1962 e 1987 sobre dias de comerciários (30/10 e 28/10): validade duvidosa após a Lei 9.093/1995; não incluídas.

### Vitória (ES)

Arquivo: `data/mun/3205309.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 08/09 | Nossa Senhora da Vitória | Feriado | — | Lei municipal nº 1.732/1967 | [Lei municipal de Vitória nº 1.732, de 31/03/1967, art. 1º; Ato Normativo TJES nº 176/2026](https://camarasempapel.cmv.es.gov.br/Arquivo/Documents/legislacao/html/L17321967.html) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 1.732/1967 | [Lei municipal de Vitória nº 1.732, de 31/03/1967, art. 1º](https://camarasempapel.cmv.es.gov.br/Arquivo/Documents/legislacao/html/L17321967.html) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

Não incluído / pendente de verificação:

- N. Sra. da Penha municipal: coincide com o feriado estadual desde 2020 (não duplicado); regra anterior a 2020 não confirmada.
- 2021: antecipações (PL 57/2021) não confirmadas oficialmente.

### Goiânia (GO)

Arquivo: `data/mun/5208707.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 24/05 | Nossa Senhora Auxiliadora — Padroeira de Goiânia. | Feriado | — | Lei municipal de 1956 | [Lei municipal de Goiânia de 1956; feriado municipal confirmado pelo Decreto estadual GO nº 10.091/2022](https://legisla.casacivil.go.gov.br/api/v2/pesquisa/legislacoes/105599/pdf) | 2026-12-17 |
| 24/10 | Aniversário de Goiânia | Feriado | — | Lei municipal nº 6.968/1991 | [Lei municipal de Goiânia nº 6.968, de 19/06/1991](https://www.goiania.go.gov.br/html/gabinete_civil/sileg/dados/legis/1991/lo_19910619_000006968.html) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 100/1951 | [Lei municipal de Goiânia nº 100, de 11/12/1951, conforme Decreto municipal nº 2.673/2022](https://www.goiania.go.gov.br/Download/legislacao/diariooficial/2022/do_20220614_000007819.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional na mesma data (ex.: Sexta-feira da Paixão, Finados, 12 de outubro) não são duplicados.

### São Luís (MA)

Arquivo: `data/mun/2111300.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 29/06 | São Pedro | Feriado | — | Lei municipal | [Resolução-GP TJMA nº 131/2025 e Portaria PRMA nº 04/2026 (feriado municipal)](https://www.tjma.jus.br/midia/portal/noticia/519639/tjma-divulga-os-feriados-forenses-de-2026) | 2026-12-17 |
| 08/09 | Aniversário de São Luís e Natividade de Nossa Senhora | Feriado | — | Lei municipal | [Portaria PRMA nº 04/2026 (MPF) e calendário forense TJMA 2026 (feriado municipal)](https://www.mpf.mp.br/o-mpf/unidades/pr-ma/noticias/portaria-prma-ndeg-04-de-15-de-janeiro-de-2026-1-1.pdf) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição | Feriado | — | Lei municipal nº 3.432/1996 | [Lei municipal de São Luís nº 3.432, de 06/02/1996, conforme Portaria Presi SJMA nº 952](https://trf1.jus.br/sjma/conteudo/files/SEI_17059481_Portaria_Presi_952.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- Texto da Lei 3.432/1996 não obtido.

### Belo Horizonte (MG)

Arquivo: `data/mun/3106200.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 15/08 | Assunção de Nossa Senhora | Feriado | — | Lei municipal nº 11.397/2022, Anexo V | [Lei municipal de Belo Horizonte nº 11.397, de 30/08/2022, art. 2º e Anexo V (antes, Lei nº 1.327/1967)](https://portal.trt3.jus.br/internet/institucional/calendario/downloads/ra-trt3_setpoe-167_2023-orig.pdf) | 2026-12-17 |
| 08/12 | Imaculada Conceição | Feriado | — | Lei municipal nº 11.397/2022, Anexo V | [Lei municipal de Belo Horizonte nº 11.397, de 30/08/2022, art. 2º e Anexo V (antes, Lei nº 1.327/1967)](https://portal.trt3.jus.br/internet/institucional/calendario/downloads/ra-trt3_setpoe-167_2023-orig.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 11.397/2022, Anexo V | [Lei municipal de Belo Horizonte nº 11.397, de 30/08/2022, art. 2º e Anexo V (antes, Lei nº 1.327/1967)](https://portal.trt3.jus.br/internet/institucional/calendario/downloads/ra-trt3_setpoe-167_2023-orig.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

### Campo Grande (MS)

Arquivo: `data/mun/5002704.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 13/06 | Santo Antônio — Padroeiro de Campo Grande. | Feriado | — | Lei municipal nº 3.901/2001 | [Lei municipal de Campo Grande nº 3.901, de 29/10/2001](https://www.campogrande.ms.gov.br/cgnoticias/noticia/no-dia-do-padroeiro-missa-campal-reune-5-mil-fieis-na-praca-do-radio/) | 2026-12-17 |
| 26/08 | Aniversário de Campo Grande | Feriado | — | Lei municipal | [Prefeitura de Campo Grande — calendário de festividades (feriado municipal)](https://www.campogrande.ms.gov.br/principais-festividades/) | 2026-12-17 |

Não incluído / pendente de verificação:

- 2021 (e possivelmente 2022): feriados antecipados por lei municipal na pandemia; o app mostra as datas regulares.
- Corpus Christi: tratado como ponto facultativo em fontes secundárias; não incluído.

### Cuiabá (MT)

Arquivo: `data/mun/5103403.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 08/04 | Fundação de Cuiabá | Feriado | — | Lei municipal; Decreto nº 11.585/2025 | [Decreto municipal de Cuiabá nº 11.585/2025 (calendário de 2026), com base nas Leis nº 1.077/1968, 3.991/2000 e 5.576/2012](https://gazetamunicipal.cuiaba.mt.gov.br/api/editions/viewPdf/11540) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição | Feriado | 2012–… | Lei municipal nº 5.576/2012 | [Decreto municipal de Cuiabá nº 11.585/2025; Lei municipal nº 5.576/2012](https://gazetamunicipal.cuiaba.mt.gov.br/api/editions/viewPdf/11540) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal; Decreto nº 11.585/2025 | [Decreto municipal de Cuiabá nº 11.585/2025 (calendário de 2026)](https://gazetamunicipal.cuiaba.mt.gov.br/api/editions/viewPdf/11540) | 2026-12-17 |

Não incluído / pendente de verificação:

- Correspondência entre cada lei municipal citada e cada data não confirmada no texto das leis.

### Belém (PA)

Arquivo: `data/mun/1501402.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 08/12 | Nossa Senhora da Conceição | Feriado | — | Lei municipal nº 6.306/1967 | [Lei municipal de Belém nº 6.306, de 01/03/1967, art. 1º](https://sistemas.belem.pa.gov.br/leisedecretos-api/lei/1509) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 6.306/1967 | [Lei municipal de Belém nº 6.306, de 01/03/1967, art. 1º](https://sistemas.belem.pa.gov.br/leisedecretos-api/lei/1509) | 2026-12-17 |
| 06/11/2025 | Feriado da COP30 — Somente em 2025; não se aplicou a serviços essenciais. | Feriado | ano único | Lei municipal nº 10.212/2025 | [Lei municipal de Belém nº 10.212, de 15/10/2025](https://cdn-belem.n2gov.com.br/uploads/1011.pdf) | 2026-12-17 |
| 07/11/2025 | Feriado da COP30 — Somente em 2025; não se aplicou a serviços essenciais. | Feriado | ano único | Lei municipal nº 10.212/2025 | [Lei municipal de Belém nº 10.212, de 15/10/2025](https://cdn-belem.n2gov.com.br/uploads/1011.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

Não incluído / pendente de verificação:

- Círio de Nazaré e Recírio não são feriados legais; Recírio é ponto facultativo por decreto anual.

### João Pessoa (PB)

Arquivo: `data/mun/2507507.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 24/06 | São João | Feriado | — | Lei municipal nº 8.805/1999 | [Lei municipal de João Pessoa nº 8.805, de 23/06/1999 (altera a Lei nº 796/1967)](https://sapl.joaopessoa.pb.leg.br/norma/pesquisar?numero=8805&ano=1999) | 2026-12-17 |
| 05/08 | Nossa Senhora das Neves — Padroeira de João Pessoa. | Feriado | — | Lei municipal nº 8.805/1999 | [Lei municipal de João Pessoa nº 8.805/1999 (altera a Lei nº 796/1967)](https://sapl.joaopessoa.pb.leg.br/norma/pesquisar?numero=8805&ano=1999) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição | Feriado | — | Lei municipal nº 8.805/1999 | [Lei municipal de João Pessoa nº 8.805/1999 (altera a Lei nº 796/1967)](https://sapl.joaopessoa.pb.leg.br/norma/pesquisar?numero=8805&ano=1999) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional na mesma data (ex.: Sexta-feira da Paixão, Finados, 12 de outubro) não são duplicados.

### Recife (PE)

Arquivo: `data/mun/2611606.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 24/06 | São João | Feriado | — | Lei municipal | [Lista oficial de feriados das comarcas do TJPE (atualizada em 14/01/2026)](https://portal.tjpe.jus.br/web/portal/servicos/consulta/feriados/feriados-oficiais-nas-comarca-de-pernambuco) | 2026-12-17 |
| 16/07 | Nossa Senhora do Carmo — Padroeira do Recife. | Feriado | — | Lei municipal | [Lista oficial de feriados das comarcas do TJPE; calendário forense 2026](https://portal.tjpe.jus.br/web/portal/servicos/consulta/feriados/feriados-oficiais-nas-comarca-de-pernambuco) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição | Feriado | — | Lei municipal | [Lista oficial de feriados das comarcas do TJPE](https://portal.tjpe.jus.br/web/portal/servicos/consulta/feriados/feriados-oficiais-nas-comarca-de-pernambuco) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional na mesma data (ex.: Sexta-feira da Paixão, Finados, 12 de outubro) não são duplicados.

Não incluído / pendente de verificação:

- Número da lei municipal (citada como Lei nº 9.777/1967) não confirmado no texto.

### Teresina (PI)

Arquivo: `data/mun/2211001.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 16/08 | Aniversário de Teresina | Feriado | 1994–… | Lei municipal nº 2.275/1994 | [Lei municipal de Teresina nº 2.275, de 11/01/1994, conforme Portaria TRE-PI nº 479/2025](https://www.tre-pi.jus.br/legislacao/portarias-normativas-tre-pi/portarias-2025/arquivos-2025/portaria-presidencia-tre-pi-no-479-2025/@@display-file/file/portaria-presidencia-tre-pi-no-479-de-13-de-outubo-2025.pdf) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição | Feriado | 1994–… | Lei municipal nº 2.275/1994 | [Lei municipal de Teresina nº 2.275, de 11/01/1994, conforme Portaria TRE-PI nº 479/2025](https://www.tre-pi.jus.br/legislacao/portarias-normativas-tre-pi/portarias-2025/arquivos-2025/portaria-presidencia-tre-pi-no-479-2025/@@display-file/file/portaria-presidencia-tre-pi-no-479-de-13-de-outubo-2025.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- Antecipações de 2020 (08/12 → 22/05) e 2021 (16/08 → 31/03) vistas só em fontes secundárias; o app mostra as datas regulares.

### Curitiba (PR)

Arquivo: `data/mun/4106902.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 08/09 | Nossa Senhora da Luz dos Pinhais — Padroeira de Curitiba. | Feriado | — | Lei municipal nº 3.015/1967 | [Lei Municipal de Curitiba nº 3.015, de 24/08/1967, conforme Decreto Municipal nº 95/2024](https://mid.curitiba.pr.gov.br/2024/00429306.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 3.015/1967 | [Lei Municipal de Curitiba nº 3.015, de 24/08/1967, conforme Decreto Municipal nº 95/2024](https://mid.curitiba.pr.gov.br/2024/00429306.pdf) | 2026-12-17 |

Notas:

- Feriados municipais que apenas repetem um feriado nacional na mesma data (Finados, Sexta-feira da Paixão) não são duplicados.

Não incluído / pendente de verificação:

- Consciência Negra 2013–2023: lei municipal 14.224/2013 suspensa pelo TJ-PR (fonte secundária); não incluído.

### Rio de Janeiro (RJ)

Arquivo: `data/mun/3304557.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 20/01 | Dia de São Sebastião — Padroeiro da cidade. | Feriado | — | Lei Orgânica do Município, art. 26 | [Lei Orgânica do Município do Rio de Janeiro, art. 26](https://www.rio.rj.gov.br/dlstatic/10112/4946719/4126916/Lei_Organica_MRJ_comaltdo205.pdf) | 2026-12-17 |
| 01/03 | Aniversário do Rio de Janeiro — Não é feriado. | Data comemorativa | — | Lei Orgânica do Município, art. 27 | [Lei Orgânica do Município do Rio de Janeiro, art. 27](https://www.rio.rj.gov.br/dlstatic/10112/4946719/4126916/Lei_Organica_MRJ_comaltdo205.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados. 23/04 e 20/11 também constam de lei municipal (fonte secundária), mas já são feriados estaduais.

### Natal (RN)

Arquivo: `data/mun/2408102.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 06/01 | Santos Reis | Feriado | — | Lei municipal nº 1.617/1967 | [Lei municipal de Natal nº 1.617, de 17/01/1967, art. 1º, a](https://sapl.natal.rn.leg.br/media/sapl/public/normajuridica/1967/3397/lei01617-67.pdf) | 2026-12-17 |
| 20/11 | Dia da Consciência Negra — A partir de 2024 coincide com o feriado nacional. | Feriado | 2014–2023 | Lei municipal nº 6.458/2014 | [Lei municipal de Natal nº 6.458, de 28/04/2014](https://sapl.natal.rn.leg.br/media/sapl/public/normajuridica/2014/8503/lei06458-14.pdf) | 2026-12-17 |
| 21/11 | Nossa Senhora da Apresentação — Padroeira de Natal. | Feriado | — | Lei municipal nº 1.617/1967 | [Lei municipal de Natal nº 1.617, de 17/01/1967, art. 1º, d](https://sapl.natal.rn.leg.br/media/sapl/public/normajuridica/1967/3397/lei01617-67.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 1.617/1967 | [Lei municipal de Natal nº 1.617, de 17/01/1967, art. 1º, c](https://sapl.natal.rn.leg.br/media/sapl/public/normajuridica/1967/3397/lei01617-67.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

### Porto Velho (RO)

Arquivo: `data/mun/1100205.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 24/01 | Instalação de Porto Velho e São Francisco de Sales | Feriado | 1980–… | Lei municipal nº 190/1980 | [Lei municipal de Porto Velho nº 190, de 14/10/1980, art. 1º](https://sapl.portovelho.ro.leg.br/media/sapl/public/normajuridica/1980/4274/lei_190_14-10-1980.pdf) | 2026-12-17 |
| 24/05 | Nossa Senhora Auxiliadora — Padroeira de Porto Velho. | Feriado | 1980–… | Lei municipal nº 190/1980 | [Lei municipal de Porto Velho nº 190, de 14/10/1980, art. 1º](https://sapl.portovelho.ro.leg.br/media/sapl/public/normajuridica/1980/4274/lei_190_14-10-1980.pdf) | 2026-12-17 |
| 02/10 | Criação do Município e Santa Terezinha | Feriado | 1980–… | Lei municipal nº 190/1980 | [Lei municipal de Porto Velho nº 190, de 14/10/1980, art. 1º](https://sapl.portovelho.ro.leg.br/media/sapl/public/normajuridica/1980/4274/lei_190_14-10-1980.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

Não incluído / pendente de verificação:

- 2020: 02/10 antecipado para 12/06 pelo Decreto 16.715/2020 (não verificado no texto).
- Terça de Carnaval (Lei 2.190/2014) declarada inconstitucional pelo TJRO; não incluída.

### Boa Vista (RR)

Arquivo: `data/mun/1400100.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 20/01 | São Sebastião | Feriado | 1984–… | Lei municipal nº 104/1984 | [Lei municipal de Boa Vista nº 104, de 06/09/1984, art. 1º](https://sapl.boavista.rr.leg.br/media/sapl/public/normajuridica/1984/916/lei_no_104_de_03_de_setembro_de_1984.pdf) | 2026-12-17 |
| 29/06 | São Pedro | Feriado | 1984–… | Lei municipal nº 104/1984 | [Lei municipal de Boa Vista nº 104, de 06/09/1984, art. 1º](https://sapl.boavista.rr.leg.br/media/sapl/public/normajuridica/1984/916/lei_no_104_de_03_de_setembro_de_1984.pdf) | 2026-12-17 |
| 09/07 | Aniversário de Boa Vista | Feriado | 1990–… | Lei municipal nº 227/1990 | [Lei municipal de Boa Vista nº 227, de 06/07/1990](https://sapl.boavista.rr.leg.br/media/sapl/public/normajuridica/1990/1069/lei_no_227_de_06_de_julho_de_1990.pdf) | 2026-12-17 |
| 20/11 | Dia Municipal da Consciência Negra — A partir de 2024 coincide com o feriado nacional. | Feriado | 2016–2023 | Lei municipal nº 1.705/2016 | [Lei municipal de Boa Vista nº 1.705, de 14/06/2016](https://sapl.boavista.rr.leg.br/media/./sapl/public/normajuridica/2016/318/318_texto_integral.pdf) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição | Feriado | 1984–… | Lei municipal nº 104/1984 | [Lei municipal de Boa Vista nº 104, de 06/09/1984, art. 1º](https://sapl.boavista.rr.leg.br/media/sapl/public/normajuridica/1984/916/lei_no_104_de_03_de_setembro_de_1984.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

### Porto Alegre (RS)

Arquivo: `data/mun/4314902.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 02/02 | Nossa Senhora dos Navegantes e Iemanjá | Feriado | — | Lei municipal nº 3.033/1967 (red. Lei nº 13.591/2023) | [Lei Municipal de Porto Alegre nº 3.033, de 30/06/1967, art. 1º, a, com redação da Lei nº 13.591, de 02/08/2023](https://www.camarapoa.rs.gov.br/draco/processos/136951/Lei_13591_-_Promulgada.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 3.033/1967 | [Lei Municipal de Porto Alegre nº 3.033/1967, art. 1º (feriados móveis)](https://prefeitura.poa.br/gcs/noticias/aniversario-de-porto-alegre-nao-e-feriado-municipal) | 2026-12-17 |

Notas:

- Feriados municipais que apenas repetem um feriado nacional na mesma data (Finados, Sexta-feira da Paixão) não são duplicados.
- O aniversário de Porto Alegre (26/03) não é feriado municipal, segundo a Prefeitura.

Não incluído / pendente de verificação:

- Consciência Negra (Leis 9.252/2003 e 11.971/2015) suspensas/declaradas inconstitucionais pelo TJ-RS segundo imprensa; não incluído.

### Florianópolis (SC)

Arquivo: `data/mun/4205407.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 23/03 | Aniversário de Florianópolis | Feriado | — | Lei municipal nº 832/1967 | [Lei Municipal de Florianópolis nº 832, de 27/06/1967, art. 2º; lista de feriados locais do TJSC](https://www.tjsc.jus.br/documents/10181/11662/Feriados+locais/c816f00c-66e6-4a40-0c5c-3e4b61a7be41) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 832/1967 | [Lei Municipal de Florianópolis nº 832/1967, art. 2º; confirmado como feriado pela Prefeitura](https://www.pmf.sc.gov.br/noticias/index.php?pagina=notpagina&noti=24726) | 2026-12-17 |

Notas:

- Feriados municipais que apenas repetem um feriado nacional na mesma data (Finados, Sexta-feira da Paixão) não são duplicados.

Não incluído / pendente de verificação:

- Consciência Negra 2010–2023 (Lei municipal 8.046/2009): vigência não confirmada em fonte oficial; não incluído.

### Aracaju (SE)

Arquivo: `data/mun/2800308.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 17/03 | Emancipação Política de Aracaju | Feriado | — | Lei municipal | [Calendário 2026 do HU-UFS/Ebserh (Boletim de Serviço nº 464/2026), feriado municipal](https://www.gov.br/hubrasil/pt-br/hospitais-universitarios/regiao-nordeste/hu-ufs/acesso-a-informacao/boletim-de-servico/2026/boletim-servico-no-464-de-15-de-janeiro-de-2026.pdf) | 2026-12-17 |
| 24/06 | São João | Feriado | 2010–… | Lei municipal nº 3.805/2009 | [Lei municipal de Aracaju nº 3.805, de 03/12/2009; calendário 2026 do HU-UFS/Ebserh](https://www.gov.br/hubrasil/pt-br/hospitais-universitarios/regiao-nordeste/hu-ufs/acesso-a-informacao/boletim-de-servico/2026/boletim-servico-no-464-de-15-de-janeiro-de-2026.pdf) | 2026-12-17 |
| 08/12 | Nossa Senhora da Conceição — Padroeira de Aracaju. | Feriado | — | Lei municipal | [Calendário 2026 do HU-UFS/Ebserh (Boletim de Serviço nº 464/2026), feriado municipal](https://www.gov.br/hubrasil/pt-br/hospitais-universitarios/regiao-nordeste/hu-ufs/acesso-a-informacao/boletim-de-servico/2026/boletim-servico-no-464-de-15-de-janeiro-de-2026.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 3.805/2009 | [Calendário 2026 do HU-UFS/Ebserh (Boletim de Serviço nº 464/2026); Lei municipal nº 3.805/2009](https://www.gov.br/hubrasil/pt-br/hospitais-universitarios/regiao-nordeste/hu-ufs/acesso-a-informacao/boletim-de-servico/2026/boletim-servico-no-464-de-15-de-janeiro-de-2026.pdf) | 2026-12-17 |

Não incluído / pendente de verificação:

- Números das leis municipais não confirmados no texto; datas e classificação confirmadas em documento oficial federal.
- 2020: São João antecipado para 25/05 (Lei 5.310/2020, fonte secundária).

### São Paulo (SP)

Arquivo: `data/mun/3550308.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 25/01 | Aniversário de São Paulo | Feriado | — | Lei municipal nº 14.485/2007, art. 10 | [Lei municipal de São Paulo nº 14.485, de 19/07/2007, art. 10](https://saopaulo.sp.leg.br/iah/fulltext/leis/L14485.pdf) | 2026-12-17 |
| 20/11 | Dia da Consciência Negra — A partir de 2024 coincide com o feriado nacional. | Feriado | …–2023 | Lei municipal nº 14.485/2007, arts. 9º e 10 | [Lei municipal de São Paulo nº 14.485, de 19/07/2007, arts. 9º e 10](https://saopaulo.sp.leg.br/iah/fulltext/leis/L14485.pdf) | 2026-12-17 |
| Páscoa +60 dias | Corpus Christi | Feriado | — | Lei municipal nº 14.485/2007, art. 10 | [Lei municipal de São Paulo nº 14.485, de 19/07/2007, art. 10](https://saopaulo.sp.leg.br/iah/fulltext/leis/L14485.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.

Não incluído / pendente de verificação:

- 2020: a Lei municipal 17.341/2020 autorizou antecipar feriados por decreto (pandemia); decretos não verificados.

### Palmas (TO)

Arquivo: `data/mun/1721000.json` · situação: com dados

| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |
|---|---|---|---|---|---|---|
| 19/03 | São José — Padroeiro de Palmas. | Feriado | 1996–… | Lei municipal nº 577/1996 | [Lei municipal de Palmas nº 577, de 02/04/1996, art. 1º, III](https://legislativo.palmas.to.gov.br/media/leis/LEI%20ORDINARIA%20N%C2%BA%20577%20de%2002-04-1996%2013-18-58.pdf) | 2026-12-17 |
| 20/05 | Aniversário de Palmas | Feriado | — | Lei municipal nº 108/1991 | [Lei municipal de Palmas nº 108/1991, mantida pela Lei nº 577/1996, art. 2º](https://legislativo.palmas.to.gov.br/media/leis/LEI%20ORDINARIA%20N%C2%BA%20577%20de%2002-04-1996%2013-18-58.pdf) | 2026-12-17 |

Notas:

- Feriados locais que apenas repetem um feriado nacional (ou estadual) na mesma data não são duplicados.
- Corpus Christi é ponto facultativo por decreto anual em Palmas.
