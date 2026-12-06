<div align="center">

<img src="docs/banner.svg" alt="Wii Mobile â€” seu jogo de Wii, direto no celular" width="100%">

<br>

<a href="https://github.com/juninhopedreirochernobill-a11y/wii-mobile/releases/latest">
  <img alt="Baixar APK" src="https://img.shields.io/badge/â¬‡_BAIXAR_APK-FFC400?style=for-the-badge&logo=android&logoColor=0B1730&labelColor=FFC400&color=FFC400">
</a>
<a href="https://github.com/juninhopedreirochernobill-a11y/wii-mobile/releases">
  <img alt="VersÃ£o" src="https://img.shields.io/github/v/release/juninhopedreirochernobill-a11y/wii-mobile?style=for-the-badge&label=vers%C3%A3o&labelColor=0B1730&color=FFC400">
</a>

<img alt="Android 7+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0B1730">
<img alt="arm64-v8a" src="https://img.shields.io/badge/arm64--v8a-20%20MB-FFC400?style=for-the-badge&labelColor=0B1730">
<img alt="GPLv2+" src="https://img.shields.io/badge/licen%C3%A7a-GPLv2%2B-6C4BD6?style=for-the-badge&labelColor=0B1730">

<br><br>

**Um lanÃ§ador Android em portuguÃªs para jogar seus backups de Wii com o Dolphin.**<br>
Escolha a pasta do jogo, toque em **JOGAR** e ajuste os grÃ¡ficos sem sair da tela inicial.

</div>

---

## âœ¨ O que Ã©

O **Wii Mobile** Ã© um fork do [Dolphin Emulator](https://github.com/dolphin-emu/dolphin) com uma tela inicial feita para quem sÃ³ quer jogar: sem menus complicados, sem configurar controle no primeiro uso.

O app **nÃ£o inclui nenhum jogo**. Ele lÃª o arquivo `.rvz`, `.iso`, `.wbfs` ou `.gcm` que vocÃª jÃ¡ possui, direto da pasta escolhida no celular â€” nada Ã© copiado e o jogo nÃ£o sai do seu armazenamento.

> ðŸŽ® Feito pensando em **LEGO Batman 2: DC Super Heroes (Wii)**, mas funciona com outros jogos de Wii e GameCube compatÃ­veis com o Dolphin.

## ðŸš€ Recursos

- ðŸ“‚ **SeleÃ§Ã£o de pasta via SAF** â€” escolha uma vez, a permissÃ£o fica salva.
- ðŸ”Ž **DetecÃ§Ã£o automÃ¡tica** de jogos na pasta e subpastas, com tÃ­tulo, ID e tamanho.
- â–¶ï¸ **BotÃ£o JOGAR** logo abaixo da biblioteca.
- ðŸŽ›ï¸ **Ajustes grÃ¡ficos na tela inicial**: renderizador, resoluÃ§Ã£o, proporÃ§Ã£o, MSAA, shaders, VSync, widescreen e FPS.
- ðŸ•¹ï¸ **Controles de toque jÃ¡ configurados** para Wii Remote + Nunchuk.
- ðŸ‡§ðŸ‡· **Interface em portuguÃªs**, tema escuro e layout adaptÃ¡vel.
- ðŸ“´ **Sem anÃºncios, sem contas, sem telemetria adicional.**

## ðŸ“² Como jogar

1. **Instale o APK** disponÃ­vel na aba [Releases](https://github.com/juninhopedreirochernobill-a11y/wii-mobile/releases/latest).
2. **Extraia o ZIP do jogo** no celular. VocÃª deve ficar com um arquivo terminado em `.rvz` (ou `.iso`/`.wbfs`).
3. Abra o **Wii Mobile** e toque em **Selecionar pasta do jogo**.
4. Escolha a pasta onde o arquivo do jogo estÃ¡.
5. Confira o jogo encontrado, ajuste os grÃ¡ficos se quiser e toque em **JOGAR**.

A pasta fica salva. Nas prÃ³ximas vezes, basta abrir o app e tocar em **JOGAR**. Para trocar de jogo, use **Trocar pasta do jogo**.

## ðŸŽ›ï¸ ConfiguraÃ§Ãµes grÃ¡ficas

| OpÃ§Ã£o | PadrÃ£o | Dica |
|---|---|---|
| Renderizador | OpenGL | Vulkan pode ser mais rÃ¡pido em alguns aparelhos, mas Ã© mais instÃ¡vel |
| ResoluÃ§Ã£o interna | **1x** | 2x/3x/4x sÃ³ para celulares potentes |
| ProporÃ§Ã£o | AutomÃ¡tica | 16:9 forÃ§ado tambÃ©m funciona bem |
| MSAA | Desligado | Custa muito desempenho |
| Shaders | HÃ­brido | "Especializado" Ã© mais leve, mas trava na primeira vez de cada efeito |
| VSync | Desligado | |
| Hack widescreen | Desligado | Pode esticar a imagem em alguns jogos |
| Mostrar FPS | Ligado | Ajuda a acompanhar o desempenho |
| Controles de toque | Ligado | Wii Remote + Nunchuk |

As configuraÃ§Ãµes sÃ£o aplicadas **antes** de iniciar o jogo. O link **ConfiguraÃ§Ãµes avanÃ§adas do Dolphin** abre a interface original do emulador para Ã¡udio, controles, sobreposiÃ§Ã£o e outros ajustes.

## âš¡ Desempenho

LEGO Batman 2 Ã© um jogo relativamente pesado para emulaÃ§Ã£o em celular:

- **Celular intermediÃ¡rio:** pode ficar abaixo de 30 FPS, principalmente em fases abertas.
- **Snapdragon 8 Gen 1 / 8 Gen 2 / 8 Gen 3 ou equivalente:** tende a rodar bem em 1x.
- **Se estiver lento:** mantenha 1x, MSAA desligado, shaders hÃ­bridos e teste o Vulkan.
- Este Ã© um emulador com traduÃ§Ã£o dinÃ¢mica (JIT) â€” **nÃ£o Ã© um port nativo** do jogo. O desempenho depende da CPU e da GPU do aparelho.

## ðŸ§© InstalaÃ§Ã£o

- Android **7.0 (API 24)** ou superior.
- Apenas **arm64-v8a** (praticamente todos os celulares dos Ãºltimos anos).
- O APK Ã© assinado com chave de **debug** para instalaÃ§Ã£o direta. Se o Android/Play Protect avisar sobre "app desconhecido", isso Ã© esperado em builds sideloaded.
- Tamanho aproximado: **20 MB**.

## ðŸ”§ Compilar do cÃ³digo-fonte

PrÃ©-requisitos:

- JDK **17+** (testado com 21)
- Android SDK **35**
- NDK **27.2.12479018**
- CMake **3.22.1**

```bat
git clone --recursive https://github.com/juninhopedreirochernobill-a11y/wii-mobile.git
cd wii-mobile\Source\Android
gradlew.bat :app:assembleDebug
```

APK gerado em:

```
app\build\outputs\apk\debug\app-debug.apk
```

> A primeira compilaÃ§Ã£o nativa leva vÃ¡rios minutos e exige submodules inicializados (`git submodule update --init --recursive`).

## ðŸ—‚ï¸ Estrutura

```
Source/Android/app/src/main/java/org/dolphinemu/dolphinemu/ui/launcher/
â”œâ”€â”€ LauncherActivity.kt   # tela inicial, seleÃ§Ã£o de pasta, JOGAR e grÃ¡ficos
â””â”€â”€ GameScanner.kt        # varredura SAF + leitura do cabeÃ§alho do disco
```

O restante do cÃ³digo Ã© o **Dolphin 2506**, mantendo o pacote Android original (`org.dolphinemu.dolphinemu`) e o `applicationId` `com.wiimobile`.

## ðŸ“¦ VersÃµes

| VersÃ£o | Data | Destaques |
|---|---|---|
| **1.0.0** | 06/12/2026 | Primeira versÃ£o: tela inicial, seleÃ§Ã£o de pasta, detecÃ§Ã£o de jogos, JOGAR, ajustes grÃ¡ficos e controles de toque |

Veja o [CHANGELOG.md](CHANGELOG.md) para os detalhes.

## â“ Perguntas frequentes

**O jogo vem incluÃ­do?**  
NÃ£o. O repositÃ³rio e o APK nÃ£o contÃªm nenhum arquivo de jogo. Use apenas backups que vocÃª possui legalmente.

**Ã‰ um port nativo do LEGO Batman 2?**  
NÃ£o. Ã‰ o Dolphin rodando o jogo original de Wii via emulaÃ§Ã£o.

**Funciona no meu celular?**  
Precisa de Android 7+ e arm64. O desempenho varia muito conforme o chip grÃ¡fico.

**Por que o antivÃ­rus/Play Protect reclama?**  
Porque o APK Ã© assinado com chave de debug e instalado fora da Play Store. O cÃ³digo-fonte completo estÃ¡ neste repositÃ³rio.

## ðŸ™ CrÃ©ditos e licenÃ§a

- Baseado no **[Dolphin Emulator](https://github.com/dolphin-emu/dolphin)** â€” Copyright Dolphin Emulator Project â€” **GPLv2+**.
- Este fork tambÃ©m Ã© distribuÃ­do sob **GPLv2+**. Veja [COPYING](COPYING) e a pasta [LICENSES](LICENSES).
- Wii, LEGO Batman 2 e marcas relacionadas pertencem aos seus respectivos donos.
- Este projeto **nÃ£o Ã© afiliado** Ã  Nintendo, LEGO, Warner Bros. ou ao time do Dolphin.

<div align="center">
<sub>Feito com carinho para quem sÃ³ quer jogar. ðŸŽ®</sub>
</div>
