dependencies {
    implementation(project(":common"))
    compileOnly("gg.cristalix:wada:4.0.6")
    compileOnly("gg.cristalix:diamondpaper:1.2.23")
    compileOnly("ru.cristalix.core:bukkit-api:1.8.9")
    compileOnly("org.jetbrains:annotations:26.0.2")
}

tasks {
    jar {
        dependsOn(":common:jar")
        dependsOn(":mod:bundle")

        from(
            configurations.runtimeClasspath.get()
                .map { if (it.isDirectory) it else zipTree(it) }
        )
        from(project(":mod").layout.buildDirectory.file("libs/mod-bundle-$version.jar")) {
            into("mods")
            rename { "wada-mod.jar" }
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}