import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    id("pisca.kmp.library")
    id("pisca.kmp.web")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.coroutines.core)
        }
        // Les golden tests des moteurs tournent sur le vrai SpeciesPack, lu par core:packs.
        jvmTest.dependencies {
            implementation(project(":core:packs"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// ENF-9.1, Q9 : les moteurs sont couverts à 100 %, lignes et branches, par les tests de ce module. Une branche
// inatteignable se supprime du code, elle ne s'exclut pas d'ici. Le seuil du reste est dans pisca.root.
kover {
    reports {
        filters { includes { packages("tech.foyang.pisca.core.domain.engine") } }
        verify {
            rule("Moteurs : 100 % des lignes et des branches") {
                minBound(100, CoverageUnit.LINE)
                minBound(100, CoverageUnit.BRANCH)
            }
        }
    }
}
