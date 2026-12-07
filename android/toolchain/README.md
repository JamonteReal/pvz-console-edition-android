# Local toolchain stand-in

`local-sysroot-arm64.cmake` builds for Android arm64 with a host clang (18+)
and a prebuilt NDK sysroot, for machines where the official NDK cannot be
downloaded. It expects the sysroot at `/opt/ndkdl/sysroot` and the NDK's
compiler-rt copied into clang's resource dir (`$(clang -print-resource-dir)/lib/linux`).

For real builds use the official NDK's `build/cmake/android.toolchain.cmake`
(Android Studio / Gradle does this for you).
