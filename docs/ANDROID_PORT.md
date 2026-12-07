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
| SDK compiles fully for Android | In progress (see below) |
| Repo-side Windows-only code made portable | Not started |
| Gradle/NDK Android Studio project + APK packaging | Not started |
| CI build with the official NDK | Not started |
| Boots on a device | Not started (needs your game files) |

### Remaining SDK compile errors (local arm64 build)

- `src/ui/window_sdl.cpp` and `include/rex/ui/surface_gnulinux.h` include X11/xcb
  headers on every Linux build; need an Android branch (ANativeWindow surface).
- `src/ui/vulkan/vulkan_presenter.cpp` expects `rex/ui/surface_android.h`
  (leftover Xenia hook): needs to be written.
- `src/core/threading_posix.cpp` uses robust mutexes
  (`PTHREAD_MUTEX_ROBUST`, `pthread_mutex_consistent`), which Bionic lacks.

### Known repo-side work (from the audit)

- `src/game_edition.cpp`: game importer is Windows-only (BCrypt,
  `GetOpenFileNameW`). Android needs a different import flow.
- DXGI frame-pacing hook, WIC screenshots: Windows-only, to be stubbed or
  replaced on Android.
- `src/crt_compat.cpp`: unguarded SSE4.1 intrinsics.
- The codegen step must run with a host build of `rexglue`, not the Android one.

## Building the SDK for Android today

```sh
android/fetch-sdk.sh
cmake -S android/.sdk/rexglue-sdk -B build-android -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE=$ANDROID_NDK/build/cmake/android.toolchain.cmake \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=28 \
  -DCMAKE_BUILD_TYPE=Release -DREXGLUE_ENABLE_TRACY=OFF
ninja -C build-android rexruntime rexgpu-xenos
```

This stops at the errors listed above for now.
