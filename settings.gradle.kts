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

rootProject.name = "treep"

include(
    ":android:app-passenger",
    ":android:app-partner",
    ":core:common",
    ":core:designsystem",
    ":core:navigation",
    ":core:firebase",
    ":core:identity",
)
