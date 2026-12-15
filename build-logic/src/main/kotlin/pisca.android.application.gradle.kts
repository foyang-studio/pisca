// Point d'entrée Android. AGP 9 compile Kotlin lui-même : pas de plugin kotlin-android.

// Une version publiée (étiquette v*) ne doit jamais être signée avec la clé de debug du spike.
check(providers.environmentVariable("GITHUB_REF").orNull?.startsWith("refs/tags/v") != true) {
    "Release étiquetée : la signature de publication n'est pas encore configurée (ci.md §4). Refus de signer avec la clé de debug."
}
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("pisca.quality")
}

android {
    namespace = "tech.foyang.pisca"
    compileSdk {
        version = release(Android.COMPILE_SDK) { minorApiLevel = Android.COMPILE_SDK_MINOR }
    }
    defaultConfig {
        applicationId = "tech.foyang.pisca"
        minSdk = Android.MIN_SDK
        targetSdk = Android.TARGET_SDK
        versionCode = 1
        versionName = providers.gradleProperty("pisca.versionName").get()
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signature de développement au spike ; la clé de publication viendra des secrets (ci.md §4).
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
