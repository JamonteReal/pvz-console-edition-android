<p align="center">
  <img src="docs/images/logo.png" alt="Plants vs. Zombies: Console Edition" width="460">
</p>

<p align="center">
  <b>The Xbox 360 version of Plants vs. Zombies, ported to Android, with touch controls.</b>
</p>

---

> **Status: work in progress.** There is no playable APK yet. The ReXGlue runtime now
> builds for Android arm64; the game itself, the Android app project and device testing
> are still to come. Progress is tracked in [docs/ANDROID_PORT.md](docs/ANDROID_PORT.md).

The Xbox Live Arcade release of Plants vs. Zombies was the "deluxe" console edition:
local Versus, two-player Co-op, extra mini-games and a few things the PC version never
got.

This repository starts from a Windows port of that release: a static recompilation
made with [ReXGlue](https://github.com/rexglue/rexglue-sdk), where the original PowerPC
code is translated to native code and runs without an emulator. The Windows port added
full mouse controls. This project takes it to **Android phones and tablets (arm64)**, with
touch working like the PC mouse mode.

**No game files are included.** You need your own copy of the Xbox 360 game: the XBLA
package or a disc image.

## Goals

- **The whole console game on Android.** Adventure, every mini-game, puzzle and survival
  mode, Zen Garden, the shop, the Almanac and the multiplayer modes.
- **Touch controls in PC style.** Tap a seed packet, then tap a tile to plant, or drag
  the packet onto the lawn. Tap the sun to collect it. This builds on the PC mode of the
  Windows port, which already supports drag-to-plant.
- **Gamepads** over Bluetooth or USB, as on the console.
- **Vulkan rendering** and native arm64 code, with no emulator underneath.

## How it works

- The game code is recompiled from your own `default.xex`, the same way as the Windows
  build. Generated code and game data are never committed.
- The ReXGlue SDK has no official Android build, so it is built from source with the
  Android NDK. Our changes to it live in
  [android/patches/](android/patches/) and are applied by
  [android/fetch-sdk.sh](android/fetch-sdk.sh).
- SDL3, which the SDK already uses, provides the Android activity, window, audio
  (AAudio / OpenSL ES), gamepads and touch input. Rendering goes through Vulkan.

## Progress

| Step | Status |
| --- | --- |
| ReXGlue SDK patched to build for Android arm64 | Done |
| SDK runtime and GPU plugin link for Android | Done |
| Game's own sources compile for Android | Done (game code itself needs your codegen) |
| Windows-only code in this repo made portable | In progress |
| Android Studio / Gradle project and APK packaging | Not started |
| CI build with the official NDK | Not started |
| Game import on Android (choosing your game files) | Not started |
| Boots on a device | Not started |
| Touch controls | Not started |

The detailed list, with open questions, is in [docs/ANDROID_PORT.md](docs/ANDROID_PORT.md).

## Building

There is nothing to install yet. To try the SDK build for Android:

```sh
android/fetch-sdk.sh
cmake -S android/.sdk/rexglue-sdk -B build-android -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE=$ANDROID_NDK/build/cmake/android.toolchain.cmake \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=28 \
  -DCMAKE_BUILD_TYPE=Release -DREXGLUE_ENABLE_TRACY=OFF
ninja -C build-android rexruntime rexgpu-xenos
```

The Windows build still works as before (Windows x64, Visual Studio 2022+ with C++,
Clang/LLVM, CMake, Ninja, Python 3.10+):

```powershell
.\setup.ps1 -Build -Package 'C:\path\to\584109FF\000D0000\<package>'
```

Technical notes for the Windows port are in [docs/technical-notes.md](docs/technical-notes.md),
and the original Windows README in Russian is [README.ru.md](README.ru.md). The game's code
is generated from your own copy of the game, so neither build can produce a playable game
without it.

Supported game build: TitleID `584109FF`, version `0.0.1.4`. Other builds are rejected,
because the recompiled code is tied to this exact executable.

## AI assistance

This project is built with the help of AI tools, mainly [Claude Code](https://claude.com/claude-code).
They are used for reverse engineering, writing code and documentation, and testing.

## Legal

This is an unofficial fan project. It is not affiliated with or endorsed by PopCap Games,
Electronic Arts, Microsoft or Google. *Plants vs. Zombies* and its logo are trademarks of
their owners. The repository contains no game data. To play, you need a copy of the game
you own.

The recompiler and runtime are [ReXGlue](https://github.com/rexglue/rexglue-sdk), which
builds on the [Xenia](https://xenia.jp) project. Their licenses are in
[third_party/](third_party/).
