<div align="center">

<img src="docs/banner.svg" alt="Wii Mobile — seu jogo de Wii, direto no celular" width="100%">

<br>

<a href="https://github.com/juninhopedreirochernobill-a11y/wii-mobile/releases/latest">
  <img alt="Baixar APK" src="https://img.shields.io/badge/⬇_BAIXAR_APK-FFC400?style=for-the-badge&logo=android&logoColor=0B1730&labelColor=FFC400&color=FFC400">
</a>
<a href="https://github.com/juninhopedreirochernobill-a11y/wii-mobile/releases">
  <img alt="Versão" src="https://img.shields.io/github/v/release/juninhopedreirochernobill-a11y/wii-mobile?style=for-the-badge&label=vers%C3%A3o&labelColor=0B1730&color=FFC400">
</a>

<img alt="Android 7+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0B1730">
<img alt="arm64-v8a" src="https://img.shields.io/badge/arm64--v8a-20%20MB-FFC400?style=for-the-badge&labelColor=0B1730">
<img alt="GPLv2+" src="https://img.shields.io/badge/licen%C3%A7a-GPLv2%2B-6C4BD6?style=for-the-badge&labelColor=0B1730">

<br><br>

**Um lançador Android em português para jogar seus backups de Wii com o Dolphin.**<br>
Escolha a pasta do jogo, toque em **JOGAR** e ajuste os gráficos sem sair da tela inicial.

</div>

---

## ✨ O que é

O **Wii Mobile** é um fork do [Dolphin Emulator](https://github.com/dolphin-emu/dolphin) com uma tela inicial feita para quem só quer jogar: sem menus complicados, sem configurar controle no primeiro uso.

O app **não inclui nenhum jogo**. Ele lê o arquivo `.rvz`, `.iso`, `.wbfs` ou `.gcm` que você já possui, direto da pasta escolhida no celular — nada é copiado e o jogo não sai do seu armazenamento.

> 🎮 Feito pensando em **LEGO Batman 2: DC Super Heroes (Wii)**, mas funciona com outros jogos de Wii e GameCube compatíveis com o Dolphin.

## 🚀 Recursos

- 📂 **Seleção de pasta via SAF** — escolha uma vez, a permissão fica salva.
- 🔎 **Detecção automática** de jogos na pasta e subpastas, com título, ID e tamanho.
- ▶️ **Botão JOGAR** logo abaixo da biblioteca.
- 🎛️ **Ajustes gráficos na tela inicial**: renderizador, resolução, proporção, MSAA, shaders, VSync, widescreen e FPS.
- 🕹️ **Controles de toque já configurados** para Wii Remote + Nunchuk.
- 🇧🇷 **Interface em português**, tema escuro e layout adaptável.
- 📴 **Sem anúncios, sem contas, sem telemetria adicional.**

## 📲 Como jogar

1. **Instale o APK** disponível na aba [Releases](https://github.com/juninhopedreirochernobill-a11y/wii-mobile/releases/latest).
2. **Extraia o ZIP do jogo** no celular. Você deve ficar com um arquivo terminado em `.rvz` (ou `.iso`/`.wbfs`).
3. Abra o **Wii Mobile** e toque em **Selecionar pasta do jogo**.
4. Escolha a pasta onde o arquivo do jogo está.
5. Confira o jogo encontrado, ajuste os gráficos se quiser e toque em **JOGAR**.

A pasta fica salva. Nas próximas vezes, basta abrir o app e tocar em **JOGAR**. Para trocar de jogo, use **Trocar pasta do jogo**.

## 🎛️ Configurações gráficas

| Opção | Padrão | Dica |
|---|---|---|
| Renderizador | OpenGL | Vulkan pode ser mais rápido em alguns aparelhos, mas é mais instável |
| Resolução interna | **1x** | 2x/3x/4x só para celulares potentes |
| Proporção | Automática | 16:9 forçado também funciona bem |
| MSAA | Desligado | Custa muito desempenho |
| Shaders | Híbrido | "Especializado" é mais leve, mas trava na primeira vez de cada efeito |
| VSync | Desligado | |
| Hack widescreen | Desligado | Pode esticar a imagem em alguns jogos |
| Mostrar FPS | Ligado | Ajuda a acompanhar o desempenho |
| Controles de toque | Ligado | Wii Remote + Nunchuk |

As configurações são aplicadas **antes** de iniciar o jogo. O link **Configurações avançadas do Dolphin** abre a interface original do emulador para áudio, controles, sobreposição e outros ajustes.

## ⚡ Desempenho

LEGO Batman 2 é um jogo relativamente pesado para emulação em celular:

- **Celular intermediário:** pode ficar abaixo de 30 FPS, principalmente em fases abertas.
- **Snapdragon 8 Gen 1 / 8 Gen 2 / 8 Gen 3 ou equivalente:** tende a rodar bem em 1x.
- **Se estiver lento:** mantenha 1x, MSAA desligado, shaders híbridos e teste o Vulkan.
- Este é um emulador com tradução dinâmica (JIT) — **não é um port nativo** do jogo. O desempenho depende da CPU e da GPU do aparelho.

## 🧩 Instalação

- Android **7.0 (API 24)** ou superior.
- Apenas **arm64-v8a** (praticamente todos os celulares dos últimos anos).
- O APK é assinado com chave de **debug** para instalação direta. Se o Android/Play Protect avisar sobre "app desconhecido", isso é esperado em builds sideloaded.
- Tamanho aproximado: **20 MB**.

## 🔧 Compilar do código-fonte

Pré-requisitos:

- JDK **17+** (testado com 21)
- Android SDK **35**
- NDK **27.2.12479018**
- CMake **3.22.1**

```bat
git clone --recursive https://github.com/juninhopedreirochernobill-a11y/wii-mobile.git
cd wii-mobile/Source/Android
gradlew.bat :app:assembleDebug
```

APK gerado em:

```
app\build\outputs\apk\debug\app-debug.apk
```

> A primeira compilação nativa leva vários minutos e exige submodules inicializados (`git submodule update --init --recursive`).

## 🗂️ Estrutura

```
Source/Android/app/src/main/java/org/dolphinemu/dolphinemu/ui/launcher/
├── LauncherActivity.kt   # tela inicial, seleção de pasta, JOGAR e gráficos
└── GameScanner.kt        # varredura SAF + leitura do cabeçalho do disco
```

O restante do código é o **Dolphin 2506**, mantendo o pacote Android original (`org.dolphinemu.dolphinemu`) e o `applicationId` `com.wiimobile`.

## 📦 Versões

| Versão | Data | Destaques |
|---|---|---|
| **1.0.0** | 06/12/2026 | Primeira versão: tela inicial, seleção de pasta, detecção de jogos, JOGAR, ajustes gráficos e controles de toque |

Veja o [CHANGELOG.md](CHANGELOG.md) para os detalhes.

## ❓ Perguntas frequentes

**O jogo vem incluído?**  
Não. O repositório e o APK não contêm nenhum arquivo de jogo. Use apenas backups que você possui legalmente.

**É um port nativo do LEGO Batman 2?**  
Não. É o Dolphin rodando o jogo original de Wii via emulação.

**Funciona no meu celular?**  
Precisa de Android 7+ e arm64. O desempenho varia muito conforme o chip gráfico.

**Por que o antivírus/Play Protect reclama?**  
Porque o APK é assinado com chave de debug e instalado fora da Play Store. O código-fonte completo está neste repositório.

## 🙏 Créditos e licença

- Baseado no **[Dolphin Emulator](https://github.com/dolphin-emu/dolphin)** — Copyright Dolphin Emulator Project — **GPLv2+**.
- Este fork também é distribuído sob **GPLv2+**. Veja [COPYING](COPYING) e a pasta [LICENSES](LICENSES).
- Wii, LEGO Batman 2 e marcas relacionadas pertencem aos seus respectivos donos.
- Este projeto **não é afiliado** à Nintendo, LEGO, Warner Bros. ou ao time do Dolphin.

<div align="center">
<sub>Feito com carinho para quem só quer jogar. 🎮</sub>
</div>
