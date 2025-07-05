pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = System.getenv("REPO_C7X_USERNAME") ?: System.getenv("C7X_USERNAME")
                password = System.getenv("REPO_C7X_PASSWORD") ?: System.getenv("C7X_PASSWORD")
            }
        }
        maven {
            url = uri("https://repo.c7x.dev/repository/prison/")
            credentials {
                username = System.getenv("REPO_C7X_USERNAME") ?: System.getenv("CRI_REPO_LOGIN")
                password = System.getenv("REPO_C7X_PASSWORD") ?: System.getenv("CRI_REPO_PASSWORD")
            }
        }
    }
}

rootProject.name = "wada-addons"
include("common")
include("mod")
include("plugin")
include("test-server")

include("test-mod")