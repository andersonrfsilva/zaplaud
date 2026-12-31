# Zaplaud

Cliente nativo do [Habblaud](https://github.com/andersonrfsilva/habblaud) para Android, iPad, Linux e macOS: acompanhe
seus agentes de IA, leia as conversas, responda a perguntas e aprovações e envie mensagens.

![Zaplaud no Linux, com agentes simulados](docs/imagens/conversa.png)

- Conversas ao vivo e histórico, com Markdown, código e o uso de ferramentas recolhido.
- Aprovações e perguntas respondidas de onde você estiver, com avisos no Android e no desktop.
- Vários servidores numa lista só, com subagentes e cota semanal.

Projeto independente, sem vínculo oficial com o Habblaud. Os pacotes de Android e Linux, quando publicados, ficam em
[Releases](https://github.com/andersonrfsilva/zaplaud/releases). Para compilar, veja
[Compilar e instalar](#compilar-e-instalar) (Android) e [Desktop](docs/desktop.md).

O Zaplaud é um projeto separado do servidor. Todos os recursos dependem do Habblaud de `andersonrfsilva/habblaud`; com o
[projeto original](https://github.com/marmottajr/habblaud) ele lê conversas, responde a aprovações e, com um [patch](patches/README.md), envia mensagens
(veja [Recursos e limites](#recursos-e-limites)).

| Pasta | Conteúdo |
| --- | --- |
| `android/shared` | Telas, regras e transporte comuns (Kotlin Multiplatform) |
| `android/app` | Aplicativo Android |
| `android/desktop` | Aplicativo Linux e macOS |
| `ios/` | Aplicativo iPad |
| `scripts/` | Testes em aparelho ou simulador e publicação |

Testes locais, sem servidor nem aparelho:

```bash
android/gradlew -p android :shared:testAndroidHostTest :shared:jvmTest :app:testDebugUnitTest
```

## Aplicativo Android (Zaplaud)

O Zaplaud, cliente nativo Android, acompanha sessões e contatos sem a interface do escritório. Requer Android 8.0 (API 26) ou
superior e uma instalação do Habblaud com login remoto configurado. O endereço deve apontar para a **porta remota**, nunca
para a porta local sem autenticação. O aplicativo aceita vários servidores ao mesmo tempo, com login por servidor; informe
endereço, usuário e senha de cada um. As sessões aparecem em uma lista única, com filtro por servidor. A senha não é
persistida. HTTPS usa a validação normal de certificado e nome do Android.

O aplicativo acompanha o tema claro ou escuro do sistema. As mensagens exibem Markdown selecionável, incluindo
listas, tabelas e código; links abrem ao toque. HTML não é interpretado. Imagens embutidas e arquivos de imagem
do servidor carregam sozinhos. Imagens de outros sites só carregam ao tocar em "Carregar imagem", sem enviar o
login do Habblaud. O limite é de 10 MB; imagens grandes demais ou que falham exibem um aviso.
Para buscar sessões, puxe a lista para baixo com firmeza estando no topo. A busca fica fixa acima da lista até ser fechada pelo X ou pelo Voltar.
Para gerar capturas dos dois temas com dados fictícios, execute `scripts/android-screens.sh` com o AVD
`habblaud034` disponível. As imagens ficam em `/tmp/android-screens/`.

Com a autorização remota `terminal`, o aplicativo chama e dispensa contatos (os personagens do elenco do
escritório). O omp também precisa do auxiliar do host; o ZeroClaw não usa esse auxiliar. Sessões omp encerradas
podem ser retomadas com o contato escolhido (o último a usá-la aparece primeiro) ou com um contato **Novo**, de
nome e visual sorteados, mesmo sem contato livre na pasta. Um pedido sem confirmação não é
reenviado automaticamente. Os avatares usam a mesma arte do escritório e ficam em cache privado no aparelho. O nome
do contato aparece junto ao avatar; toque longo nos ícones de ação mostra sua função. Com as mensagens liberadas, o
menu da conversa de um agente do omp abre o **Bate-papo paralelo**: perguntas respondidas sem interromper o agente e
fora da conversa dele, como na janela lateral da página.

### Entregas da sessão

No menu da conversa, abra **Entregas da sessão**. A lista mostra os trabalhos concluídos na conversa aberta.
Toque numa entrega para ler o pedido e a resposta e use **Baixar** junto ao arquivo desejado.
Para consultar a lista e baixar anexos, o servidor precisa ter Entregas habilitadas e autorizar `terminal`
na conexão. Na porta remota, peça ao operador que confira `HABBLAUD_REMOTE_ALLOW`.

### Acesso neste servidor

Em **Configurações**, selecione o servidor e consulte **Acesso neste servidor**. O painel mostra o acesso da conexão
atual; não altera permissões:

- **Conversas e recentes:** leitura do histórico e das conversas (`terminal`).
- **Mensagens e anexos:** envio (`messages`), só com a proteção `messageSessionGuard` anunciada pelo servidor.
- **Responder aprovações e perguntas:** envio de decisões (`permissions`).
- **Arquivos:** navegador da pasta de trabalho, que precisa estar habilitado no servidor, além de `terminal`.

Cada linha mostra **Liberado**, **Bloqueado** ou **Não informado pelo servidor**. Se algo estiver bloqueado, peça ao
operador que confira `HABBLAUD_REMOTE_ALLOW` e se o recurso está ativo. Se faltar a proteção de sessão, peça que
verifique a versão do servidor.

### Compilar e instalar

Instale JDK 17 ou superior e o Android SDK com `platforms;android-37.0` e ferramentas de build. Na raiz do repositório:

```bash
android/gradlew -p android :app:assembleDebug
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

Para gerar o APK release assinado, configure fora do repositório as variáveis `HABBLAUD_KEYSTORE` (caminho do
keystore), `HABBLAUD_KEYSTORE_PASSWORD`, `HABBLAUD_KEY_ALIAS` e `HABBLAUD_KEY_PASSWORD`. Também podem ser propriedades
Gradle em `~/.gradle/gradle.properties`. Use uma chave persistente do operador e não versione chaves nem senhas.

Para uso diário no aparelho pessoal, use o release assinado com a chave atual, guardada fora do repositório.
Preserve essa chave e mantenha um backup seguro: trocar de chave exige desinstalar o app e perde login e rascunhos.
Não instale o debug por cima para uso diário; ele continua disponível para desenvolvimento.

```bash
android/gradlew -p android :app:assembleRelease
adb install -r android/app/build/outputs/apk/release/app-release.apk
```

Sem as quatro informações de assinatura, o build release falha. Também é possível instalar o APK assinado diretamente
no aparelho, permitindo a instalação pelo aplicativo de origem quando o Android solicitar.
O release usa R8 para otimizar e reduzir código e recursos. Antes de distribuir mudanças nas regras de otimização,
valide login, lista, conversa, envio, avatar e notificação no emulador com a fixture e compare as métricas no aparelho.

Antes de distribuir um APK release ou um IPA, some 1 ao `versionCode` em `android/app/build.gradle.kts` e ao
`CURRENT_PROJECT_VERSION` nas duas configurações em `ios/Zaplaud.xcodeproj/project.pbxproj`. Ajuste `versionName`
e `MARKETING_VERSION` e faça o commit `chore(zaplaud): versão X.Y (N)`. O `versionCode` nunca diminui nem se repete.

### Publicar a atualização do Android

`scripts/publicar-zaplaud.sh` compila uma tag anotada, confere pacote, versão e assinatura e publica no Updater:

```bash
scripts/publicar-zaplaud.sh <tag> --build-only              # APK em dados/entregas/, sem publicar
PUBLISH_TOKEN=... scripts/publicar-zaplaud.sh <tag> "notas" # publica o mesmo arquivo
```

1. Gere com `--build-only` e teste esse APK no aparelho.
2. Publique a mesma tag: o script reaproveita o arquivo testado.
3. Só na primeira vez, marque o app `zaplaud` como público no painel do Updater; até lá os aparelhos não o enxergam.

O `versionName` só tem números e pontos, sempre sobe e nunca se repete. Para voltar atrás, publique o código antigo com
um número **maior**: o Android não instala versão menor por cima.

### Publicar a atualização do desktop

`scripts/publicar-zaplaud-desktop.sh` assina o pacote de uma tag anotada, confere a assinatura e publica no Updater:

```bash
scripts/publicar-zaplaud-desktop.sh <tag> linux --build-only                      # compila, assina e confere em dados/entregas/
scripts/publicar-zaplaud-desktop.sh <tag> macos --arquivo <zip do Mac> --build-only
PUBLISH_TOKEN=... scripts/publicar-zaplaud-desktop.sh <tag> linux|macos "notas"   # publica o mesmo arquivo
```

1. O `.zip` do macOS sai do Mac, pela mesma tag: comandos em [docs/desktop.md](docs/desktop.md#publicar).
2. Só na primeira vez, marque `zaplaud-linux-x64` e `zaplaud-macos-arm64` como públicos no painel do Updater.
3. A versão é o mesmo `versionName` do Android. Cada plataforma tem a sua última versão: publicar só uma é permitido.

A chave privada fica em `~/.config/habblaud/zaplaud-desktop.pem`, só na máquina que publica, e precisa de backup: sem ela
nenhum desktop instalado aceita outra atualização, e cada um terá de ser reinstalado à mão. Para trocar a chave, publique
antes uma versão assinada com a antiga que já traga a nova chave pública.

### Testes instrumentados com fixture

A CI Android executa a suíte instrumentada completa em emulador x86_64 isolado com KVM, Java 17, Node 22.12 e SDK
Android. A fixture escolhe uma porta local dinâmica, encaminhada junto à porta 14748. A CI usa somente a fixture de
laboratório, nunca um servidor de produção. O processo exige KVM e encerra a fixture e os encaminhamentos ao terminar.

A fixture é do servidor: clone o `andersonrfsilva/habblaud` ao lado deste repositório (ou informe a pasta em
`HABBLAUD_REPO`) e rode `npm ci` nele. O workflow [Android](.github/workflows/android.yml) faz o mesmo na CI; o job
`verificar` roda testes de host, lint, build de debug e build de release com R8 e chave descartável.

Para reproduzir o gate instrumentado, com um emulador ou aparelho isolado
conectado ao `adb`, execute `python3 scripts/android-instrumented-ci.py` na raiz. O script inicia a fixture,
configura os encaminhamentos, executa `:app:connectedDebugAndroidTest` e valida os resultados XML, incluindo a
presença de `FixtureUiInstrumentedTest`. São necessários Python 3, Java 17, Node 22.12 ou superior e Android SDK
com `platforms;android-37.0` e `build-tools;36.0.0`; a CI usa um emulador API 35 com KVM. Sem KVM, o workflow avisa e não
executa a etapa instrumentada.
Quando executa a instrumentação, o workflow coleta diagnósticos, relatórios, resultados de testes e logs como artefato.

Use um emulador ou aparelho conectado e execute os comandos na raiz do repositório. Em um terminal, mantenha a
fixture isolada aberta:

```bash
cd ../habblaud && npx tsx scripts/android-smoke.ts --port 14748 --allow terminal,permissions,messages
```

Aguarde o JSON com `ready: true`. Anote a porta de `localUrl`, escolhida pela fixture a cada inicialização. Em outro
terminal, substitua `PORTA_LOCAL` por essa porta e execute:

Em um emulador isolado, instale os APKs:

```bash
android/gradlew -p android :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
```

```bash
adb reverse tcp:14748 tcp:14748
adb reverse tcp:PORTA_LOCAL tcp:PORTA_LOCAL
android/gradlew -p android :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.fixture=true \
  -Pandroid.testInstrumentationRunnerArguments.fixtureLocalPort=PORTA_LOCAL
```

A instrumentação cria um pedido real pela porta local da fixture, aprova na interface e consulta a decisão registrada.
As duas portas são exclusivas do laboratório; não as encaminhe para um servidor de produção. Sem fixture ou argumentos,
os testes falham em vez de serem ignorados. Pare a fixture com `Ctrl+C` ao terminar.

### Conexão HTTP

O endereço do servidor aceita `http://` ou `https://`, com host e porta, em qualquer rede. Endereço com caminho
diferente de `/`, usuário embutido, query ou fragmento é recusado.

**HTTP não cifra senha nem cookie.** Quem estiver no caminho da conexão pode interceptar ou alterar esses dados e
usar a sessão para mandar comandos aos agentes. Cada autenticação HTTP exige confirmação, sem bloquear redes locais
ou VPN. Uma VPN não garante proteção; HTTPS é recomendado.

### Recursos e limites

Na porta remota, as travas de `HABBLAUD_REMOTE_ALLOW` são independentes. O aplicativo não as altera:

| Recurso | Autorização remota |
| --- | --- |
| Lista de sessões abertas | Login |
| Recentes e conversas vivas ou históricas | `terminal` |
| Chamar, dispensar ou retomar contato (omp) | `terminal` e auxiliar do host disponível |
| Chamar, dispensar ou retomar contato (ZeroClaw) | `terminal`, sem auxiliar do host |
| Mensagens, anexos e interrupção omp | `messages` e `messageSessionGuard` no `/api/access` |
| Respostas a aprovações e perguntas | `permissions` |

Para usar todos, o operador precisa liberar `terminal,permissions,messages` e habilitar os recursos correspondentes no
servidor. Um servidor antigo sem `messageSessionGuard` permite leitura conforme as demais travas, mas não recebe
mensagens ou controles do Android. Veja o contrato em [Servidor](https://github.com/andersonrfsilva/habblaud/blob/main/server/README.md#api).

**Compatibilidade com o upstream.** O servidor do upstream ([marmottajr/habblaud](https://github.com/marmottajr/habblaud))
atende só parte do aplicativo. Login, lista de sessões, recentes, conversas e respostas a aprovações e perguntas
funcionam, conforme `HABBLAUD_REMOTE_ALLOW` e os recursos ligados no servidor. Mensagens ficam bloqueadas no aplicativo,
porque o upstream não anuncia `messageSessionGuard` nem confere `expectedSessionId`; o [patch](patches/README.md) resolve
isso enquanto o [PR #347](https://github.com/marmottajr/habblaud/pull/347) não é aceito. Interrupção (`POST /api/messages/control`) e sessões omp não existem no upstream (conferido na versão 1.2.0).
Para usar todos os recursos, rode o servidor [andersonrfsilva/habblaud](https://github.com/andersonrfsilva/habblaud).

Recentes cobre até 150 sessões dos últimos 7 dias. A conversa começa com até 500 entradas dos aproximadamente 4 MiB
finais; pode haver conteúdo anterior não carregado. A janela local também é limitada. Sessões encerradas ficam somente
para leitura até serem retomadas por um contato elegível. Não há paginação de histórico nem sincronização offline de conversas.
Ao reconectar, o app pede a conversa a partir da última entrada recebida. Se o servidor não encontrar essa entrada,
envia novamente a janela recente. Com servidor atualizado, o catálogo de modelos é carregado quando necessário,
em vez de acompanhar cada atualização da lista de sessões.

Rascunhos são locais por sessão; o app não reenvia mensagens automaticamente após perda de conexão. Se o envio não for
confirmado, confira a conversa antes de tentar novamente: a primeira tentativa pode ter sido aceita.

Mensagens aceitam até 20.000 unidades UTF-16 e cinco anexos de até 15 MiB cada. O aviso de envio desaparece quando
`delivered` confirma a aceitação pela sessão/runtime; isso não indica leitura nem conclusão. No omp, o app envia mensagens no modo `aside`; a entrega depende da
extensão carregada. O botão de parar aparece enquanto o agente omp trabalha e não garante efeito imediato.
A barra da conversa mostra ícones para responder perguntas e aprovar permissões pendentes. O aviso laranja respeita a
configuração de animações do sistema. Perguntas do omp aceitam escolha única, múltipla e texto livre; omp e Codex
não aceitam `interrupt` nem `suggestion` nas decisões.

Se **Configurações** indicar que o Android bloqueou os avisos, permita as notificações do Zaplaud e do canal de alertas
nas configurações do sistema.

**Avisos.** Se ativados, os avisos de aprovação, pergunta e fim de turno dependem de um serviço em primeiro plano,
com uma notificação fixa no Android. Desativar os avisos interrompe o serviço. Se estavam ligados, voltam após
atualizar o app ou após o primeiro desbloqueio depois de reiniciar o celular; restrições de bateria do fabricante
podem impedir a retomada.
Com um servidor atualizado, o serviço recebe apenas o estado necessário aos avisos e seus eventos. Servidores
anteriores continuam funcionando, mas ainda enviam o estado completo.

O aplicativo não oferece terminal interativo nem fila offline de comandos. As sessões e conversas permanecem no
servidor.

**Atualização.** No Android, o aplicativo procura uma versão nova ao abrir (no máximo a cada 6 horas) ou em
**Configurações > Procurar atualização**. Se você aceitar, ele baixa, confere o arquivo e abre o instalador; o Android
sempre pede a sua confirmação e, na primeira vez, a permissão para instalar apps desconhecidos. A consulta vai para
`https://updater.xlinx.com.br`, que registra o seu IP e a versão instalada. O desktop consulta o mesmo
endereço (veja [Desktop](#desktop-linux-e-macos)); o iPad não se atualiza sozinho.

## Desktop (Linux e macOS)

O [Zaplaud desktop](docs/desktop.md) usa Kotlin Compose no Linux e macOS, com builds JVM e nativos via GraalVM.

**Atualização.** O executável nativo procura uma versão nova ao abrir, a cada 6 horas e em **Configurações > Procurar
atualização**. Ele baixa, confere a assinatura e espera: só o clique em **Reiniciar e atualizar** fecha o app, troca a
versão e reabre. A primeira instalação é manual: no Linux, `bash android/desktop/install-linux.sh <tar.gz>`; no macOS,
copie o `Zaplaud Nativo.app` para uma pasta em que você possa gravar. O app do Mac é assinado ad hoc, então o macOS pode
pedir de novo a permissão do microfone depois de cada atualização.

## Aplicativo iPadOS (Zaplaud)

O Zaplaud para iPadOS tem alvo apenas para iPad, não para iPhone, e não oferece avisos. A instalação em um iPad
físico ainda não foi validada.

O código nativo do Zaplaud usa Kotlin Multiplatform e Compose Multiplatform. `android/app` mantém o host Android;
`android/shared` reúne telas, regras e transporte, com adaptadores Android e Apple. O host UIKit em
`ios/Zaplaud.xcodeproj` chama `MainViewController()` do framework estático `ZaplaudShared`. Não usa WebView.

A combinação fixada é Kotlin **2.4.21**, Compose Multiplatform **1.12.2**, Ktor **3.6.1**, AGP **9.1.1** e
Gradle **9.3.1**. O mínimo declarado é **iPadOS 14**. O CI usa **Xcode 26.4**; compilação e smoke do simulador
também passaram com **Xcode 26.3**, SDK 26.2 e runtime iOS 26.3.1 no **macOS 15.7.9**, sem downgrade.
O renderer Markdown continua na versão **0.38.0**, que publica variantes `iosArm64` e `iosSimulatorArm64`.
OkHttp e MockWebServer ficam alinhados em **5.5.1**, compatíveis com o runtime transitivo do Ktor; os testes
mantêm o artefato de compatibilidade `mockwebserver`, sem trocar as verificações de rede por mocks de funções.
A presença dos artefatos e a matriz oficial não substituem compilação nem teste em dispositivo.
O compileSdk Android sobe para **37.0** (`release(37) { minorApiLevel = 0 }`) porque Compose **1.12.1** e o OkHttp transitivo exigem esse SDK;
Compose também exige AGP **9.1** ou superior, que requer Gradle **9.3.1**. Isso não muda targetSdk **36**
nem o mínimo Android **26**. A combinação anterior falhou nas verificações de metadados AAR durante a compilação.

No iPad, o aplicativo funciona apenas em primeiro plano. Ao entrar em segundo plano, encerra streams, consultas
periódicas e uploads; ao voltar, revalida o acesso e recupera a sessão. Não solicita notificações e não avisa com o
aplicativo fechado. Os agentes continuam executando no servidor. Rascunhos são persistidos durante a edição.
Uma mensagem cujo resultado foi perdido não é reenviada automaticamente; com ID conhecido, o aplicativo consulta
o estado da operação. Cancelar uma conexão não prova que o servidor cancelou o comando.

O menu da conversa oferece [Entregas da sessão](#entregas-da-sessão), com os mesmos requisitos de acesso do Android.
Use [Acesso neste servidor](#acesso-neste-servidor) em **Configurações** para diagnosticar bloqueios da conexão.

O cookie fica no Keychain, acessível com o aparelho desbloqueado e sem sincronização pelo iCloud. Rascunhos,
anexos copiados e cache usam arquivos privados protegidos; preferências simples usam armazenamento nativo.
Trocar a identidade de assinatura ou remover o aplicativo pode perder o acesso a esses dados. O Android mantém os
nomes e formatos existentes de DataStore, cache e sessão criptografada; atualizar com a mesma assinatura, sem desinstalar.

O transporte usa Ktor com engines OkHttp e Darwin. POST e upload não têm repetição automática; redirects são
recusados e cookies ficam restritos à origem selecionada. Um limitador incremental de bytes antecede o parser SSE
do Ktor, pois o parser da versão escolhida acumula eventos sem limite próprio. Esse adaptador limita quadros,
incluindo comentários e dados multilinha; o Ktor continua sendo o único decodificador de eventos.
Uploads são binários e em fluxo, com os mesmos limites de cinco anexos e 15 MiB por arquivo.

O workflow [iPadOS](.github/workflows/ios.yml) compila o app, roda testes nativos e um smoke com fixture no simulador
Apple Silicon e gera um IPA sem assinatura. Isso não prova instalação, persistência após reassinatura ou atualização
pelo SideStore. Esses cenários, o VoiceOver e o uso com Tailscale precisam de um iPad físico.

### Compilar no Mac e gerar IPA para reassinatura

Instale Xcode, aceite a licença, conclua os componentes iniciais e instale um runtime de simulador iOS arm64.
Use JDK 17 e Node 22; o smoke também precisa do Habblaud em `HABBLAUD_REPO`, com `npm ci`. Defina `DEVELOPER_DIR` e `JAVA_HOME` se as ferramentas não forem padrão.
Android SDK `platforms;android-37.0` é necessário para os gates Android, não para o build exclusivamente Apple.
Execute na raiz do repositório:

```bash
android/gradlew -p android :shared:tasks --all
android/gradlew -p android :shared:testAndroidHostTest :app:testDebugUnitTest # requer Android SDK
bash scripts/ios-build.sh simulator
bash scripts/ios-native-tests.sh
bash scripts/ios-smoke.sh
bash scripts/ios-build.sh device
unzip -t ios/build/Zaplaud.ipa
```

O script de build exige macOS/Xcode e grava os artefatos em `ios/build/`. O IPA de dispositivo é **sem assinatura**,
destinado à reassinatura pelo SideStore, não à instalação direta. O smoke usa uma fixture isolada, nunca produção.
Os testes comuns e os testes Android pertencentes às classes extraídas ficam em `android/shared`; os testes do
host e do serviço permanecem em `android/app`. Confirme os nomes das tasks Android-KMP na listagem acima.

### SideStore e acesso ao servidor

Configure o SideStore conforme sua documentação oficial. Ative Developer Mode quando a versão do iPadOS exigir;
importe o IPA e autentique sua conta Apple no próprio dispositivo, nunca em scripts ou arquivos do repositório.
Atualizações devem manter o bundle ID, a conta e a identidade de assinatura sempre que possível. Não desinstale
como procedimento de atualização.

Uma conta gratuita normalmente permite três aplicativos ativos, incluindo o SideStore, e assinaturas de sete dias.
Faça o refresh antes do vencimento; não há garantia de renovação infalível. O SideStore usa uma VPN local para
instalação e refresh. A convivência com Tailscale precisa ser testada no iPad: talvez seja necessário alternar as
VPNs e restabelecer o Tailscale antes de usar o servidor.

HTTPS mantém validação normal de certificado e nome. HTTP arbitrário exige uma exceção ATS ampla no host, pois
o usuário escolhe a origem; isso não libera redirects ou outra origem no cliente. Cada login HTTP continua exigindo
confirmação explícita. A permissão de rede local pode ser solicitada pelo sistema ao acessar servidores da LAN.
