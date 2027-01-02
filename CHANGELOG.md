# Changelog

## 1.18.35 - 2027-01-01

- **Desempenho e inicialização:** remoção do pré-carregamento sequencial de todas as strings na abertura, cache em memória do estado local e dos hashes de sessão, busca em português sem recompilação de regex por caractere, evicção de 64 MiB no cache de conversas no desktop/iPad, eliminação da alocação de 1 MiB por avatar e decodificação de diagramas Mermaid recém-baixados fora da thread de interface.
- **UX:** login aceita Enter, permite alternar visibilidade da senha e não apaga a senha em erro de rede/URL; composição aceita NumPad Enter e exibe botão direto de Parar enquanto o agente trabalha; menu da conversa distingue "Entregas da sessão" de "Arquivos"; status offline/reconectando virou botão clicável na barra superior; confirmação de exclusão de notas mostra prévia do texto; perguntas de escolha única usam botão de opção e aprovações sem prazo não expiram imediatamente.
- **Estabilidade:** reconexão imediata do vigilante de alertas ao trocar de rede, limpeza de caches de imagem/Mermaid ao fechar sessões, timeout e leitura paralela de stderr/stdout no chaveiro desktop, e `SettingsScreen` mantém polling periódico apenas nas abas que precisam dele.

## 1.18.34 - 2026-12-31

- **Menu `/`:** navegar pelos comandos com as setas não fecha mais o app.

## 1.18.33 - 2026-12-31

- **Aprovações sem prazo:** a tela não mostra mais uma data no ano 287396.
- **Linux:** sem o `secret-tool`, o login explica o que instalar em vez de dizer que não conseguiu conectar.
- **Habblaud original:** `patches/` traz a mudança que libera o envio de mensagens no Habblaud 1.2.0, enquanto o
  [PR #347](https://github.com/marmottajr/habblaud/pull/347) não é aceito.

- O Zaplaud passa a ter repositório próprio, a partir da versão 1.18.32. As versões anteriores estão no changelog do
  [Habblaud](https://github.com/andersonrfsilva/habblaud/blob/main/CHANGELOG.md).
