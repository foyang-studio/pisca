// Point d'entrée Android. AGP 9 compile Kotlin lui-même : pas de plugin kotlin-android.
//
// Signature `release` (ci.md §4.1, ENF-0.4) : lue par quatre variables d'environnement, les mêmes sur une PR (clé
// jetable créée par le job) et sur une étiquette v* (clé définitive, environnement `release`). Sans elles, tout
// empaquetage `release` échoue avec la liste de ce qui manque. La clé de débogage ne signe jamais un build `release`.
val releaseSigningVariables =
    listOf("PISCA_RELEASE_KEYSTORE", "PISCA_RELEASE_STORE_PASSWORD", "PISCA_RELEASE_KEY_ALIAS", "PISCA_RELEASE_KEY_PASSWORD")
val releaseSigning = releaseSigningVariables.associateWith { providers.environmentVariable(it).orNull?.takeIf(String::isNotBlank) }

// Le numéro de l'essai (gradle.properties), à monter à chaque APK remis : il s'installe alors par-dessus le précédent.
val essaiNumber = providers.gradleProperty("pisca.essaiNumber").get()
val missingReleaseSigning = releaseSigning.filterValues { it == null }.keys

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
        manifestPlaceholders["appLabel"] = "Pisca"
    }
    signingConfigs {
        if (missingReleaseSigning.isEmpty()) {
            create("release") {
                storeFile = file(checkNotNull(releaseSigning.getValue("PISCA_RELEASE_KEYSTORE")))
                storePassword = releaseSigning.getValue("PISCA_RELEASE_STORE_PASSWORD")
                keyAlias = releaseSigning.getValue("PISCA_RELEASE_KEY_ALIAS")
                keyPassword = releaseSigning.getValue("PISCA_RELEASE_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Jamais la clé de débogage : sans les variables, pas de signature, et l'empaquetage est refusé plus bas.
            signingConfig = signingConfigs.findByName("release")
        }
        // L'app minifiée à essayer sur un téléphone (docs/03-architecture/essai-telephone.md). Elle ne peut pas passer pour
        // une version publiée : autre identifiant, autre nom, et la clé de débogage, que verifier-apk-release.sh refuse.
        create("essai") {
            initWith(getByName("release"))
            applicationIdSuffix = ".essai"
            versionNameSuffix = "-essai$essaiNumber"
            manifestPlaceholders["appLabel"] = "Pisca essai"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

androidComponents {
    onVariants(selector().withBuildType("essai")) { variant ->
        variant.outputs.forEach { it.versionCode.set(essaiNumber.toInt()) }
    }
}

// Refus clair, à l'exécution seulement : `check`, Lint et les builds de débogage n'ont pas besoin de la clé.
val checkReleaseSigning =
    tasks.register("checkReleaseSigning") {
        description = "Refuse un build release sans les variables de signature (ci.md §4.1)."
        val missing = missingReleaseSigning.toList()
        val keystore = releaseSigning["PISCA_RELEASE_KEYSTORE"]
        doLast {
            check(missing.isEmpty()) {
                "Signature release absente : variables manquantes ${missing.joinToString()}. La clé de débogage ne signe " +
                    "jamais un build release. Sur le poste : docs/03-architecture/signature-android.md."
            }
            check(keystore != null && File(keystore).isFile) { "PISCA_RELEASE_KEYSTORE ne désigne pas un fichier : $keystore" }
        }
    }
tasks.matching { it.name == "packageRelease" || it.name == "packageReleaseBundle" || it.name == "signReleaseBundle" }.configureEach {
    dependsOn(checkReleaseSigning)
}
