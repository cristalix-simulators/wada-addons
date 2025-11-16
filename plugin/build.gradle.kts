dependencies {
    implementation(project(":common"))
    compileOnly("gg.cristalix:wada:4.0.6")
    compileOnly("gg.cristalix:diamondpaper:1.2.50")
    compileOnly("ru.cristalix.core:bukkit-api:1.11.8")
    compileOnly("org.jetbrains:annotations:26.0.2")
}

tasks {
    jar {
        dependsOn(":common:jar")
        dependsOn(":mod:buildDefault")
        dependsOn(":mod:buildPersistent")

        from(
            configurations.runtimeClasspath.get()
                .map { if (it.isDirectory) it else zipTree(it) }
        )
        from(project(":mod").layout.buildDirectory.file("libs/default-mod-bundle-$version.jar")) {
            rename { "default-wada-mod.jar" }
            into("mods")
        }
        from(project(":mod").layout.buildDirectory.file("libs/persistent-mod-bundle-$version.jar")) {
            rename { "persistent-wada-mod.jar" }
            into("mods")
        }

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}