java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

ext {
    set("sourcePath", "test-server-${version}.jar")
    set("outputPath", "plugins/wadaAddons.jar")
}

dependencies {
    implementation(project(":common"))
    implementation(project(":plugin"))

    compileOnly("ru.cristalix.core:bukkit-api:1.15.9")
    compileOnly("gg.cristalix:diamondpaper:1.4.20")
    implementation("gg.cristalix:wada:4.15.2")
}

tasks {
    compileJava {
        dependsOn("clean")
        options.compilerArgs.add("--enable-preview")
    }

    jar {
        dependsOn(":plugin:jar")
        dependsOn(":common:jar")

        from(
            configurations.runtimeClasspath.get()
                .map { if (it.isDirectory) it else zipTree(it) }
        )

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
