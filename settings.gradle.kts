pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven(url = "https://jitpack.io") // JitPack for SceneView only
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral() // SceneView now available here
        maven(url = "https://jitpack.io")
    }
}

rootProject.name = "FYP INTI university navigation with AR"
include(":app")