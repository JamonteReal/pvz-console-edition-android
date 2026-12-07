package com.jamontereal.pvzconsole;

import java.io.File;

import org.libsdl.app.SDLActivity;

/**
 * Hosts the recompiled game. SDL's activity creates the surface, audio and
 * input; the game runs in libmain.so (SDL_main).
 */
public class PvzActivity extends SDLActivity {

    @Override
    protected String[] getLibraries() {
        // SDL is linked statically into librexruntime.so, which therefore
        // carries SDL's JNI entry points and must be loaded first.
        return new String[] { "c++_shared", "rexruntime", "main" };
    }

    @Override
    protected String[] getArguments() {
        // Game files live in the app's external files folder so they can be
        // copied in over USB (Android/data/<package>/files/game) until an
        // in-app importer exists. Saves and settings stay in internal storage.
        File external = getExternalFilesDir(null);
        File gameDir = new File(external != null ? external : getFilesDir(), "game");
        File userDir = new File(getFilesDir(), "user");
        gameDir.mkdirs();
        userDir.mkdirs();
        return new String[] {
            "--game_data_root=" + gameDir.getAbsolutePath(),
            "--user_data_root=" + userDir.getAbsolutePath(),
        };
    }
}
