# Estado atual

Atualizado em 2026-12-31.

## Release 1.18.33 (tag `v2026.12.31`)

- **GitHub:** rascunho com APK, pacote Linux x64, patch e `SHA256SUMS`. Falta o dono autorizar a publicação:
  `gh release edit v2026.12.31 -R andersonrfsilva/zaplaud --draft=false`.
- **APK:** instalado em um aparelho do dono sobre a 1.18.32, com SHA-256 conferido. Falta conferir na tela.
- **Updater:** ainda oferece a 1.18.32 no Android e a 1.18.30 no Linux. Depende do ok do dono e do `PUBLISH_TOKEN`:
  `scripts/publicar-zaplaud.sh v2026.12.31` e `scripts/publicar-zaplaud-desktop.sh v2026.12.31 linux`. Os scripts
  reaproveitam os arquivos de `dados/entregas/`.
- O `.tar.gz` do GitHub não tem os 64 bytes de assinatura; o de `dados/entregas/` e o do Updater têm.
- macOS e iPad: sem pacote desta versão. Os workflows adaptados na separação nunca rodaram.

## Habblaud original

- [PR #347](https://github.com/marmottajr/habblaud/pull/347) aberto, sem revisão. Ele sai do branch
  `feat/mensagem-confere-sessao` do fork `andersonrfsilva/habblaud`: não apague o branch antes do merge.
- Quando uma versão do Habblaud trouxer o PR, remova `patches/` e ajuste o README. Se sair uma versão sem ele, confira se
  o patch ainda aplica, pois só foi testado na 1.2.0.
- O envio foi provado com agentes simulados, não com um agente real.

## Conferência em aparelhos

As pendências anteriores à separação estão em "Conferência manual pendente", em `docs/zaplaud-paridade.md` do fork.
