# Ficha da Google Play

Textos e imagens da ficha da loja. As imagens são geradas a partir dos arquivos desta pasta:

| Arquivo | Uso na Play Console | Origem |
|---|---|---|
| `icon-512.png` | Ícone do app (512×512, PNG 32 bits) | `icon.svg`, mesmo desenho do ícone adaptativo |
| `feature-graphic.png` | Gráfico de recursos (1024×500) | `feature-graphic.html` |
| `screenshots/*.png` | Capturas de tela do telefone (1080×2160) | Emulador Android 17, versão release, estado SP e município São Paulo |

Para regenerar o ícone e o gráfico, com o Chrome instalado:

```powershell
& "C:\Program Files\Google\Chrome\Application\chrome.exe" --headless=new --hide-scrollbars --force-device-scale-factor=1 --screenshot="$PWD\feature-graphic.png" --window-size=1024,500 "file:///$PWD/feature-graphic.html"
```

## Nome do app (até 30 caracteres)

Calendário Simples

## Descrição curta (até 80 caracteres)

Calendário com feriados do Brasil. Offline, sem anúncios e sem cadastro.

## Descrição completa (até 4.000 caracteres)

Um calendário como o de papel: você abre, confere a data ou o feriado e fecha.

FERIADOS DO BRASIL
• Feriados nacionais, estaduais (todos os 27 estados) e municipais das capitais.
• Pontos facultativos federais, que você pode exibir ou esconder.
• Toque em um feriado para ver a classificação, a abrangência e a lei que o institui.
• Datas móveis, como a Paixão de Cristo, calculadas a partir da Páscoa.
• Os dados vêm de leis, decretos e portarias oficiais, e o app mostra a data da última revisão.

SIMPLES E RÁPIDO
• Visão mensal com o dia de hoje, os domingos e os feriados destacados.
• Visão anual com os 12 meses; toque em um mês para abri-lo.
• Navegue arrastando para os lados, pelas setas ou escolhendo o mês e o ano diretamente.
• Botão "Hoje" para voltar ao dia atual.
• Tema claro, escuro ou o do sistema.
• Semana começando no domingo ou na segunda-feira.

PRIVACIDADE DE VERDADE
• Funciona 100% offline, inclusive na primeira vez que você abre.
• Não pede nenhuma permissão, nem acesso à internet.
• Sem anúncios, sem compras, sem assinaturas, sem cadastro.
• Não coleta nem compartilha nenhum dado.
• O estado e o município são escolhidos por você; a localização do aparelho não é usada.

Código aberto: github.com/rogermaedo/calendario-simples

## Outros campos

- **Categoria:** Produtividade
- **Tags:** calendário, feriados
- **E-mail de contato:** appsmaedodeam@gmail.com (público, para todos os apps)
- **Site:** https://maedodeam.com.br
- **Política de privacidade:** https://github.com/rogermaedo/calendario-simples/blob/main/PRIVACY_POLICY.md
- **Países:** Brasil
- **Preço:** gratuito, sem anúncios e sem compras no app
