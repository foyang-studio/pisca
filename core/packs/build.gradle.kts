// Packs embarqués (ADR-007 §1) : copiés depuis docs/01-spec/packs par syncPacks, validés au chargement.
plugins {
    id("pisca.kmp.compose")
}

compose.resources {
    packageOfResClass = "tech.foyang.pisca.core.packs.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(project(":core:domain"))
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// La source unique est docs/01-spec/packs ; PackSyncTest échoue si la copie embarquée en diffère.
tasks.register<Sync>("syncPacks") {
    group = "pisca"
    description = "Copie les packs de docs/01-spec/packs dans les ressources de core:packs (ADR-007 §1)."
    from(rootProject.layout.projectDirectory.dir("docs/01-spec/packs")) {
        include("country/*.json", "species/*.json", "rules/*.json")
    }
    into(layout.projectDirectory.dir("src/commonMain/composeResources/files/packs"))
}

// PackSyncTest compare la copie embarquée à la source : la source est une entrée des tests, sinon
// une PR qui ne change qu'un pack source passerait sans les relancer (cache de build, revue de #13).
tasks.withType<Test>().configureEach {
    inputs
        .dir(rootProject.layout.projectDirectory.dir("docs/01-spec/packs"))
        .withPropertyName("packSources")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
