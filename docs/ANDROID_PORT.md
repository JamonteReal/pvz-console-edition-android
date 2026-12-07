# Android port: progress

Goal: an arm64 Android APK of this ReXGlue recompilation, with touch working
like the PC mouse mode (tap/drag to plant).

Last updated: 2026-12-07.

## How the port is put together

- The game code is recompiled from your own `default.xex` (codegen), exactly
  like the Windows build. Generated code and game files are never committed.
- The ReXGlue SDK 0.10.0 has no Android build. We build it from source with
  the NDK, after applying `android/patches/rexglue-sdk-0.10.0-android.patch`.
  `android/fetch-sdk.sh` clones the pinned SDK version and applies the patch.
- SDL3 (already used by the SDK) provides the Android activity, window,
  audio (AAudio/OpenSL ES) and touch input. Vulkan is used for rendering.

## Status

| Step | Status |
| --- | --- |
| SDK configures for Android arm64 (CMake) | Done |
| SDK patch: no X11/Wayland/PulseAudio on Android | Done |
| SDK patch: fibers without `ucontext` (AArch64 assembly switch) | Done, untested on device |
| SDK patch: NDK libc++ gaps (`from_chars` for floats, `clock_cast`, `jthread`) | Done |
| SDK patch: Android shared memory / thread-name init (`InitializeAndroidCore`) | Done |
| SDK patch: SDL `SDL_main` entry point for Android | Done |
| SDK patch: Android Vulkan surface (`ANativeWindow`), no X11 headers | Done |
| SDK patch: no robust mutexes / librt on Bionic | Done |
| SDK runtime (`librexruntime.so`) and GPU plugin (`librexgpu-xenos.so`) build for arm64 | Done (local toolchain) |
| SDK patch: GPU plugin found next to the runtime library (no executable folder on Android) | Done |
| Repo CMake: Android builds `libmain.so`, skips codegen and host tests when cross-compiling | Done |
| Repo sources compile for Android arm64 (26 host-side files; the rest need generated code) | Done |
| Repo-side Windows-only code made portable | Partly: see below |
| Gradle/NDK Android Studio project + APK packaging | Not started |
| CI build with the official NDK | Not started |
| Boots on a device | Not started (needs your game files) |

### Open questions in the SDK

- Content URIs (Storage Access Framework) are stubbed out: game files must be
  readable by path from app storage for now.
- The GPU plugin is looked up next to `librexruntime.so`, so the APK must
  extract native libraries (`useLegacyPackaging = true` in Gradle).
- Game and user data folders come from the `game_data_root` and
  `user_data_root` options; the Android activity will pass them as arguments.
- The fiber switch is new code and has not run on a device yet.

### Repo-side work

Done:
- `src/crt_compat.cpp`: the `roundevenf` shim uses SSE4.1 only on x86-64 and
  `FRINTN` on arm64.
- `src/deterministic_replay.cpp`: no longer needs `Windows.h`.
- `src/display_sync.cpp`: DXGI frame pacing is Windows-only; other platforms
  fall back to the game's timer.
- `cmake/rexglue.cmake`: when cross-compiling, codegen is not run (the tool
  would be built for the device). Generate code on your PC first.

Still to do:
- `src/game_edition.cpp`: the importer compiles but its non-Windows path
  rejects the full game. Android needs its own import flow (pick the XBLA
  package or ISO with the system file picker).
- Screenshots (WIC) are Windows-only.
- NDK r28 or newer is required: `src/native/replacement.cpp` uses
  `std::atomic_ref` (libc++ 19+).

## Building the SDK for Android today

```sh
android/fetch-sdk.sh
cmake -S android/.sdk/rexglue-sdk -B build-android -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE=$ANDROID_NDK/build/cmake/android.toolchain.cmake \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=28 \
  -DCMAKE_BUILD_TYPE=Release -DREXGLUE_ENABLE_TRACY=OFF
ninja -C build-android rexruntime rexgpu-xenos
```

This builds `librexruntime.so` and `librexgpu-xenos.so`.
