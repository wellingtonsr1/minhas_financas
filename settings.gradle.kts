pluginManagement {
    repositories {
        google()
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

rootProject.name = "MinhasFinancas"

include(":app")
include(":core:ui")
include(":core:domain")
include(":core:data")
include(":feature:accounts")
include(":feature:categories")
include(":feature:transactions")
include(":feature:cards")
include(":feature:budgets")
