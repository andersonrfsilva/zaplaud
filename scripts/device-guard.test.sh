#!/usr/bin/env bash
# Confere os códigos de saída da trava de aparelhos, sem tocar em nenhum.
set -euo pipefail
cd "$(dirname "$0")"
check() { # <saída esperada> <alvo> [VAR=valor...]
  local want=$1 target=$2 got=0; shift 2
  env -i PATH="$PATH" "$@" bash device-guard.sh "$target" >/dev/null 2>&1 || got=$?
  [[ $got == "$want" ]] || { echo "FALHOU: $target $* -> $got, esperado $want" >&2; exit 1; }
}
ok=ZAPLAUD_TESTE_AUTORIZADO=1
check 3 xvfb
check 0 android GITHUB_ACTIONS=true
check 3 android $ok
check 0 android $ok ANDROID_SERIAL=emulator-5554
check 3 android $ok ANDROID_SERIAL=R5CX123
check 0 android $ok ANDROID_SERIAL=R5CX123 ZAPLAUD_APARELHO_FISICO=R5CX123
check 3 android $ok ANDROID_SERIAL=R5CX123 ZAPLAUD_APARELHO_FISICO=outro
check 0 android-emulator $ok
check 0 desktop-remoto $ok
check 2 celular $ok
echo OK
