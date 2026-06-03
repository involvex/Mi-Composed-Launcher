pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MiComposedLauncher"

include(":app")
include(":core:model")
include(":core:common")
include(":core:datastore")
include(":domain:launcher")
include(":data:apps")
include(":data:workspace")
include(":data:icons")
include(":data:theme")
include(":feature:home")
include(":feature:drawer")
include(":feature:folder")
include(":feature:search")
include(":feature:settings")
include(":feature:onboarding")
