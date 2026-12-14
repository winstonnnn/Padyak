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

rootProject.name = "Padyak"

include(":app")

// Core modules: shared by every feature
include(":core:common")       // MVI base ViewModel
include(":core:designsystem") // colors, typography, reusable composables
include(":core:domain")       // models, repository interfaces, use cases (pure Kotlin)
include(":core:data")         // repository implementations (fake data for v1)

// Feature modules: one per area of the app
include(":feature:auth")
include(":feature:feed")
include(":feature:record")
include(":feature:grouprides")
include(":feature:safety")
include(":feature:profile")
