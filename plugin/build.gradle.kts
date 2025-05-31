dependencies {
    implementation(project(":common"))
    compileOnly("ru.cristalix:wada:3.11.4")
    compileOnly("gg.cristalix:diamondpaper:1.2.20")
    compileOnly("ru.cristalix.core:bukkit-api:1.7.4")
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