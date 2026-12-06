# Changelog

Todas as mudanças importantes deste projeto são documentadas aqui.

## [1.0.0] — 2026-12-06

### Adicionado

- Tela inicial **Wii Mobile** em português, com tema escuro e layout responsivo.
- Seleção da pasta do jogo via Storage Access Framework (SAF), com permissão persistente.
- Varredura recursiva da pasta em busca de `.rvz`, `.iso`, `.wbfs` e `.gcm`.
- Leitura do cabeçalho do disco para exibir título, ID e tamanho do jogo.
- Botão **JOGAR** integrado ao `EmulationActivity` do Dolphin.
- Painel de configurações gráficas aplicadas antes do boot:
  - renderizador (OpenGL/Vulkan);
  - resolução interna (1x–4x);
  - proporção da tela;
  - MSAA;
  - modo de compilação de shaders;
  - VSync, hack widescreen e exibição de FPS.
- Controles de toque ativados por padrão, com Wii Remote 1 + Nunchuk.
- Atalho para as configurações avançadas do Dolphin.
- APK only arm64-v8a, Android 7.0+, assinado para sideload.

### Limitações conhecidas

- O jogo **não** é incluído no APK; é necessário fornecer o próprio backup.
- Não é um port nativo: o desempenho depende do Dolphin e do hardware do celular.
- Build assinado com chave de debug (não destinado à Play Store).
- Configurações agressivas de desempenho (EFB hacks, underclock) ainda não fazem parte desta versão.
