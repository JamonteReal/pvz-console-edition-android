// Placeholder game library for APK builds without generated code (CI, or a
// checkout without your game). It proves the SDK, SDL and packaging work.
#include <SDL3/SDL.h>
#include <SDL3/SDL_main.h>

int main(int, char**) {
  SDL_ShowSimpleMessageBox(SDL_MESSAGEBOX_INFORMATION, "PvZ Console Edition",
                           "This build has no game code. Generate it from your own copy "
                           "of the game (see docs/ANDROID_PORT.md) and rebuild.",
                           nullptr);
  return 0;
}
