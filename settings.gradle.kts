pluginManagement {
    val sdkMavenUrl = providers.gradleProperty("pico.sdk.maven.url").orNull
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
        if (!sdkMavenUrl.isNullOrBlank()) {
            maven {
                url = uri(sdkMavenUrl)
                name = "SpatialSdkRepo"
            }
        }
    }
}
dependencyResolutionManagement {
    val sdkMavenUrl = providers.gradleProperty("pico.sdk.maven.url").orNull
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        if (!sdkMavenUrl.isNullOrBlank()) {
            maven {
                url = uri(sdkMavenUrl)
                name = "SpatialSdkRepo"
            }
        }
    }
}

rootProject.name = "Gta6Companion"

include(":app")
