# Zaplaud: para agentes de IA

Cliente Kotlin Multiplatform do Habblaud: Android (`android/app`), Linux e macOS (`android/desktop`), iPad (`ios/`) e código
comum (`android/shared/src/commonMain`). O servidor é outro repositório, por padrão em `../habblaud` (`HABBLAUD_REPO`).

- Textos ficam em `android/shared/src/commonMain/composeResources/values/strings.xml`. Mudança visível entra em "Não
  lançado" no `CHANGELOG.md`.
- Mantenha o `applicationId` e o pacote `br.com.xlinx.habblaud`, os bundle IDs, os app IDs do Updater, as chaves de
  assinatura e as variáveis `HABBLAUD_KEY*`: mudar qualquer um quebra a atualização dos apps instalados.
- `versionName` e `versionCode` só sobem. Publicação sai de tag anotada, por `scripts/publicar-zaplaud*.sh`.
- Mudança de API precisa funcionar com servidor antigo: rota ausente responde 404.
- Verificação: `android/gradlew -p android :shared:testAndroidHostTest :shared:jvmTest :app:testDebugUnitTest`; para a
  trava de aparelhos, `bash scripts/device-guard.test.sh`.
- Não versione IPs, nomes de máquinas, caminhos pessoais nem segredos: o repositório é público.
- Pendências da release e do PR no Habblaud original: `handoff/ESTADO_ATUAL.md`.

Testes em emulador, simulador, Xvfb, sessão gráfica ou aparelhos do dono só com autorização expressa dele nesta sessão,
que nomeie o alvo. "Confere aí" ou pedido de mudança não é autorização. Com ela, use `ZAPLAUD_TESTE_AUTORIZADO=1` e, no
Android, `ANDROID_SERIAL=<serial>` (aparelho físico também exige `ZAPLAUD_APARELHO_FISICO=<serial>`). Nunca injete toque,
tecla ou mouse na sessão real do dono sem essa autorização.
