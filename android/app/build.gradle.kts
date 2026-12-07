// Android app for the PvZ Console Edition recompilation.
// The native code is the repository's root CMakeLists.txt; the ReXGlue SDK
// comes from android/.sdk/rexglue-sdk (run android/fetch-sdk.sh first).
plugins {
    id("com.android.application")
}

val repoRoot = rootProject.projectDir.parentFile
val sdkDir = File(rootProject.projectDir, ".sdk/rexglue-sdk")
val sdlJava = File(sdkDir, "thirdparty/sdl3/android-project/app/src/main/java")
val stubProperty = (findProperty("pvz.stub") as String?) ?: "auto"
val buildStub = when (stubProperty) {
    "true" -> true
    "false" -> false
    else -> !File(repoRoot, "generated/default/sources.cmake").exists()
}

android {
    namespace = "com.jamontereal.pvzconsole"
    compileSdk = 35
    ndkVersion = "28.2.13676358"

    defaultConfig {
        applicationId = "com.jamontereal.pvzconsole"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-android"
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
        externalNativeBuild {
            cmake {
                arguments += listOf(
                    "-DREXSDK_DIR=${sdkDir.absolutePath}",
                    "-DREXGLUE_ENABLE_TRACY=OFF",
                    "-DANDROID_STL=c++_shared",
                    "-DPVZ_ANDROID_STUB=${if (buildStub) "ON" else "OFF"}",
                )
                targets += listOf("pvz", "rexgpu-xenos")
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = File(repoRoot, "CMakeLists.txt")
            version = "3.31.6"
        }
    }

    sourceSets {
        getByName("main") {
            java.srcDir(sdlJava)
        }
    }

    packaging {
        jniLibs {
            // The runtime loads the GPU plugin from the native library
            // directory by path, so libraries must be extracted on install.
            useLegacyPackaging = true
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            // Debug-signed so a release build installs without a keystore.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.named("preBuild") {
    doFirst {
        if (!sdlJava.isDirectory) {
            throw GradleException("ReXGlue SDK not found at $sdkDir. Run android/fetch-sdk.sh first.")
        }
    }
}
