dependencies {
    implementation(project(":common"))
    compileOnly("gg.cristalix:wada:4.0.6")
    compileOnly("gg.cristalix:diamondpaper:1.2.50")
    compileOnly("ru.cristalix.core:bukkit-api:1.11.8")
    compileOnly("org.jetbrains:annotations:26.0.2")
}

publishing {
    publications {
        create<MavenPublication>("project") {
            artifactId = "addons"
            groupId = project.group.toString()
            version = project.version.toString()
            artifact(project.tasks.jar)
            artifact(project.tasks.sourcesJar)
            artifact(project.tasks.javadocJar)
        }
    }
    repositories {
        mavenLocal()
        maven {
            val repo = if ((version as String).contains("snapshot", ignoreCase = true)) {
                "maven-snapshots"
            } else {
                "maven-releases"
            }

            url = uri("https://repo.c7x.dev/repository/$repo")
            name = "c7x-releases"
            credentials {
                username = getEnv("REPO_C7X_USERNAME", "C7X_USERNAME")
                password = getEnv("REPO_C7X_PASSWORD", "C7X_PASSWORD")
            }
        }
    }
}

tasks {
    jar {
        val modProject = project(":mod")
        val modBundle = modProject.layout.buildDirectory.file("libs/default-mod-bundle-${modProject.version}.jar")

        dependsOn(":common:jar")
        dependsOn(":mod:bundle", ":mod:stripBundleDebugInfo")

        from(
            configurations.runtimeClasspath.get()
                .map { if (it.isDirectory) it else zipTree(it) }
        )
        from(modBundle) {
            rename { "default-wada-mod.jar" }
            into("mods")
        }
        from(modBundle) {
            rename { "persistent-wada-mod.jar" }
            into("mods")
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}

fun getEnv(vararg keys: String): String {
    for (key in keys) {
        var value = System.getenv(key)
        if (value != null) return value
        value = findProperty(key) as String?
        if (value != null) return value
    }

    throw IllegalArgumentException("No environment variable '$keys'")
}
