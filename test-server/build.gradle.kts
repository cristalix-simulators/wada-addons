plugins {
    id("org.springframework.boot") version "3.4.5"
    id("io.spring.dependency-management") version "1.1.6"
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

ext {
    set("dev-outPath", "test/plugins")
    set("fileName", "${rootProject.name}-plugin-${version}.jar")
}

dependencies {
    implementation(project(":common"))
    implementation(project(":plugin"))
    implementation("dev.matswuuu.sprukkit:sprukkit-plugin:0.0.8")
    implementation("ru.cristalix.core:bukkit-api:1.8.0")
    implementation("ru.cristalix.core:custom-blocks:1.4.8")
}

tasks {
    bootJar {
        enabled = false
    }

    compileJava {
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
        archiveFileName = project.ext.get("fileName") as String
    }
}
