// Pisca — build multi-module (docs/03-architecture/modules.md, ADR-005).
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
        // Outils de la cible web (Wasm) que le plugin Kotlin télécharge : déclarés ici, car le build
        // refuse les dépôts ajoutés par les projets (FAIL_ON_PROJECT_REPOS).
        ivy("https://nodejs.org/dist") {
            name = "Distributions Node.js"
            patternLayout { artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]") }
            metadataSources { artifact() }
            content { includeModule("org.nodejs", "node") }
        }
        ivy("https://github.com/yarnpkg/yarn/releases/download") {
            name = "Distributions Yarn"
            patternLayout { artifact("v[revision]/[artifact](-v[revision]).[ext]") }
            metadataSources { artifact() }
            content { includeModule("com.yarnpkg", "yarn") }
        }
        ivy("https://github.com/WebAssembly/binaryen/releases/download") {
            name = "Distributions Binaryen"
            patternLayout { artifact("version_[revision]/[artifact]-version_[revision]-[classifier].[ext]") }
            metadataSources { artifact() }
            content { includeModule("com.github.webassembly", "binaryen") }
        }
    }
}

rootProject.name = "pisca"

include(
    ":core:model",
    ":core:domain",
    ":core:data",
    ":core:packs",
    ":core:platform",
    ":core:designsystem",
    ":core:testing",
    ":core:ui",
    ":core:charts",
    ":feature:bacs",
    ":feature:today",
    ":feature:help",
    ":feature:settings",
    ":feature:stocking",
    ":composeApp",
    ":androidApp",
    ":desktopApp",
    ":webApp",
    ":konsist",
)
