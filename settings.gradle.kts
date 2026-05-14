pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "NotesApp"

// Modulo de entrada
include(":app")

// Capa core: contratos y utilidades compartidas
include(":core:domain")
include(":core:ui")

// Capa feature: cada feature es un modulo aislado
include(":feature:notes")
