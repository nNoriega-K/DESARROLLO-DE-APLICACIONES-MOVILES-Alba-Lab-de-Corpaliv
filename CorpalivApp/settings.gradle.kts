// Los repositorios usan el MIRROR de Maven Central alojado en Google
// (maven-central.storage-download.googleapis.com), igual que AppEjemplo-API-Mirror.
// Asi las dependencias que antes bajaban de mavenCentral() se descargan desde
// dominios de Google y no dependen de repo.maven.apache.org.
// OJO: pluginManagement tiene que ser lo primero que aparece en este archivo.
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        // Mirror de Maven Central (reemplaza a mavenCentral())
        maven {
            url = uri("https://maven-central.storage-download.googleapis.com/maven2")
        }
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Mirror de Maven Central (reemplaza a mavenCentral())
        maven {
            url = uri("https://maven-central.storage-download.googleapis.com/maven2")
        }
    }
}

rootProject.name = "CorpalivApp"
include(":app")
