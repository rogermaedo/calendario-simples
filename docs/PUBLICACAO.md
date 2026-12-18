# Publicação na Google Play

A publicação é **sempre manual**. Nem o CI nem a ferramenta de feriados enviam nada à Play Store, e o repositório não contém chaves nem credenciais.

## 1. Chave de upload (uma única vez)

Crie a chave **fora do repositório** e guarde uma cópia de segurança em local seguro:

```powershell
keytool -genkeypair -v -keystore C:\chaves\calendario-simples-upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
```

Na raiz do projeto, crie `keystore.properties`. O arquivo está no `.gitignore`: **nunca** o versione.

```properties
storeFile=C:/chaves/calendario-simples-upload.jks
storePassword=…
keyAlias=upload
keyPassword=…
```

Sem esse arquivo, o build release é assinado com a chave de debug. Esse build serve só para testes locais, e a Play Console o rejeita.

Na Play Console, ative a **Assinatura de apps do Google Play** (padrão para apps novos). A Google guarda a chave de assinatura; a sua chave é apenas a de upload.

## 2. Antes de cada versão

1. Dados de feriados revisados (`tools/holidays/README.md`). No fim do ano, verifique a portaria federal de pontos facultativos do ano seguinte.
2. Incremente `versionCode` e `versionName` em `app/build.gradle.kts` e registre a versão no `CHANGELOG.md`.
3. Se a interface mudou, regenere o Baseline Profile com um emulador ou aparelho conectado:
   ```powershell
   .\gradlew :app:generateBaselineProfile
   ```
4. Rode as verificações:
   ```powershell
   .\gradlew :app:check :app:connectedDebugAndroidTest
   ```
   ```powershell
   python tools/holidays/holidays.py validate
   ```
   ```powershell
   python tools/holidays/holidays.py build --check
   ```
5. Gere os artefatos:
   ```powershell
   .\gradlew :app:bundleRelease :app:assembleRelease
   ```
   - AAB para a Play Store: `app/build/outputs/bundle/release/app-release.aab`
   - APK para testes locais: `app/build/outputs/apk/release/app-release.apk`
6. Confira o manifesto final, que não pode ter nenhuma permissão. `:app:check` já executa `verifyReleaseManifest`. Para inspecionar manualmente:
   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.1.0\aapt2.exe" dump permissions app\build\outputs\apk\release\app-release.apk
   ```
   (ajuste o caminho do SDK; neste ambiente é `C:\Android\Sdk`).

## 3. Play Console (primeira publicação)

- **Ficha da loja.**
  - Nome: "Calendário Simples".
  - Descrição curta, por exemplo: "Calendário mensal e anual com feriados do Brasil. Offline, sem anúncios."
  - Ícone 512×512: exportar de `app/src/main/res/drawable/ic_launcher_foreground.xml`.
  - Capturas do app em celular e tablet.
- **Política de privacidade.** Publique o conteúdo de `PRIVACY_POLICY.md` em uma URL pública (por exemplo, GitHub Pages do repositório) e informe a URL.
- **Segurança dos dados.** Responda "O app não coleta nem compartilha dados do usuário". Isso é coerente com o app: não há rede, SDKs de terceiros nem permissões.
- **Anúncios:** não contém. **Compras no app:** não há.
- **Classificação de conteúdo:** questionário IARC (categoria utilitário, sem conteúdo sensível).
- **Público-alvo:** maiores de 13 anos, ou "todas as idades", conforme a sua preferência. O app não coleta dados.
- **Categoria:** Produtividade (ou Ferramentas).
- **Países:** Brasil (os feriados são brasileiros).

## 4. Lançamento

1. Envie o AAB primeiro para a faixa de **teste interno**. Instale pela Play Store num aparelho real e verifique:
   - abertura;
   - feriados da sua UF e do seu município;
   - tema;
   - modo avião.
2. Promova para produção, de preferência com lançamento gradual.
3. Acompanhe "Android vitals" na Play Console: inicialização, ANRs e falhas. Os dados vêm do sistema Android e da Play, não do app.

## 5. Atualização só de feriados

1. Siga a rotina de `tools/holidays/README.md`.
2. Nova `versionCode`, nova entrada no `CHANGELOG.md` ("Dados de feriados: revisão AAAA-MM-DD"), build e envio manual, como acima.
