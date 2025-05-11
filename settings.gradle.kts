pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = System.getenv("C7X_USERNAME")
                password = System.getenv("C7X_PASSWORD")
            }
        }
    }
}

rootProject.name = "wada-addons"
include("common")
include("mod")
include("plugin")
include("test-server")
