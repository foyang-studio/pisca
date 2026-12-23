// Feature : une destination de la navigation. Garde R3 : jamais de dépendance vers une autre feature.
plugins {
    id("pisca.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:ui"))
            implementation(libs.lifecycle.viewmodel.compose)
        }
    }
}

// R3 (modules.md §3) : refusée dès la configuration, avant toute compilation.
afterEvaluate {
    configurations.forEach { configuration ->
        configuration.dependencies.withType<ProjectDependency>().forEach { dependency ->
            check(!dependency.path.startsWith(":feature:") || dependency.path == project.path) {
                "R3 : ${project.path} ne peut pas dépendre de ${dependency.path}. " +
                    "Une feature ne dépend que de core:* ; la navigation passe par une Route de core:model."
            }
        }
    }
}
