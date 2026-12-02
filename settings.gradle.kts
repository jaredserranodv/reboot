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
        // Necesario para PhotoView (com.github.Baseflow:PhotoView), que no publica en Maven Central.
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "reboot"
include(":app")
 