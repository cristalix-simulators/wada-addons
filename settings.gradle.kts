pluginManagement {
    fun getValue(key: String): String {
        var value = System.getenv(key)
        if (value == null) value = settings.extra[key] as String
        return value
    }

    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public/")
            credentials {
                username = getValue("C7X_USERNAME")
                password = getValue("C7X_PASSWORD")
            }
        }
    }
}

rootProject.name = "wada-addons"
include("common")
include("mod")
include("plugin")
include("test-server")
