# Zaplaud desktop (Linux e macOS)

## Rodar e compilar

Em `android/`, `./gradlew :desktop:run` inicia a versão JVM. No Linux, instale `secret-tool` (libsecret) com o serviço de
segredos desbloqueado: o app guarda a sessão, não a senha. `-Dzaplaud.keyring=memory` é só para testes e descarta a
sessão ao sair.

**Linux nativo:** JDK 21 para o Gradle, `zip`, GCC e o GraalVM fixado em `android/desktop/graalvm.lock`
(`bash desktop/graalvm.sh --install`). `bash desktop/native-linux.sh` gera `desktop/build/native-linux/`, com o `launch` e
o pacote `zaplaud-linux-x64.tar.gz`. `ZAPLAUD_RAPIDO=1` compila mais rápido, com binário mais lento.
Use `SKIKO_RENDER_API=SOFTWARE` apenas para diagnosticar problemas gráficos.

**macOS nativo (arm64):** no Mac, defina `GRAALVM_HOME` (GraalVM 25 com AWT), `JAVA_HOME` (JDK 17) e `ZAPLAUD_VERSION` e
rode `bash desktop/native-macos.sh`. Saem `Zaplaud Nativo.app`, assinado ad hoc, e `zaplaud-macos-arm64.zip` em
`desktop/build/native-macos/`.

Se o Kotlin falhar com `Incremental compilation failed ... DirtyData`, rode com `-Pkotlin.incremental=false`.

**Áudio do Live:** `parec` e `pacat` no Linux; SoX no macOS (`brew install sox`), com o microfone autorizado.

## Instalar

`bash android/desktop/install-linux.sh <tar.gz> [destino]` instala em `~/.local/opt/zaplaud-kotlin`, com
`versions/<versão>/`, o link `current` e um `launch` fixo. Para voltar de versão: `ln -sfn versions/<anterior> current`.
O arquivo publicado tem 64 bytes de assinatura no fim; antes de instalar à mão, tire-os com `head -c -64`.

`ZAPLAUD_HOST=usuario@host bash android/desktop/install-ssh.sh <tag> [--release]` compila a tag e instala em outro Linux.

## Publicar

`scripts/publicar-zaplaud-desktop.sh` assina com Ed25519 o texto `"<app_id>\n<versão>\n<sha256 do pacote>\n"`. A chave
privada é `~/.config/habblaud/zaplaud-desktop.pem`; a pública está em `AppUpdate.jvm.kt`. **Perder a chave obriga a
reinstalar cada desktop à mão: mantenha backup.** O Linux compila da tag; o macOS sai do Mac:

```bash
ssh <mac> 'mkdir -p ~/.cache/zaplaud-mac/src'
git archive <tag> | ssh <mac> 'tar -x -C ~/.cache/zaplaud-mac/src'
# No Mac, com android/local.properties apontando para o SDK de lá:
cd ~/.cache/zaplaud-mac/src/android && ZAPLAUD_VERSION=<versionName> bash desktop/native-macos.sh
# De volta: assina e confere; depois publique a mesma tag sem --arquivo nem --build-only
scp <mac>:.cache/zaplaud-mac/src/android/desktop/build/native-macos/zaplaud-macos-arm64.zip /tmp/
scripts/publicar-zaplaud-desktop.sh <tag> macos --arquivo /tmp/zaplaud-macos-arm64.zip --build-only
```
