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

rootProject.name = "SlateLauncher"

include(":app")
include(":core:model")
include(":core:data")
include(":core:ui")
include(":feature:home")
include(":feature:widgets")
include(":feature:drawer")
include(":feature:search")
include(":feature:settings")
