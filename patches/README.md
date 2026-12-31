# Patch para o Habblaud original

`habblaud-1.2.0-mensagens.patch` libera o envio de mensagens do Zaplaud no
[Habblaud original](https://github.com/marmottajr/habblaud), versão 1.2.0. É a mesma mudança do
[PR #347](https://github.com/marmottajr/habblaud/pull/347), sem a entrada no changelog: o servidor confere se a conversa
do agente ainda é a que estava na tela antes de entregar o texto. Quando uma versão do Habblaud trouxer o PR, este patch
deixa de ser necessário. O fork `andersonrfsilva/habblaud` já tem o recurso: não aplique nele.

Na pasta do Habblaud, com o repositório do Zaplaud ao lado:

```bash
git checkout v1.2.0
git apply --check ../zaplaud/patches/habblaud-1.2.0-mensagens.patch   # sem saída = pode aplicar
git apply ../zaplaud/patches/habblaud-1.2.0-mensagens.patch
```

Depois recompile e reinicie: `npm install && npm run start:build`, ou `npm run docker:up` no Docker. O envio também exige
`terminal,messages` em `HABBLAUD_REMOTE_ALLOW` e o plugin de mensagens (`npm run mod:install`).

Para desfazer, `git apply -R` com o mesmo arquivo, e recompile. Desfaça antes de atualizar o Habblaud.

O patch altera arquivos do Habblaud, que é MIT, © Márcio Junior.
