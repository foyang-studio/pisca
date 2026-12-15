// Formateurs, lecture TalkBack des montants, états communs (modules.md §2). Les textes vivent ici, jamais
// dans core:designsystem : celui-ci dessine, core:ui dit.
plugins {
    id("pisca.kmp.compose")
    id("pisca.kmp.web")
}

compose.resources {
    packageOfResClass = "tech.foyang.pisca.core.ui.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(project(":core:designsystem"))
        }
        jvmTest.dependencies {
            implementation(libs.compose.ui.test)
            implementation(libs.junit4)
        }
    }
}
