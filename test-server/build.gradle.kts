import dev.matswuuu.sprukkit.extension.SprukkitRemoteExtension.Remote
import dev.matswuuu.sprukkit.task.UploadDependenciesTask
import dev.matswuuu.sprukkit.task.UploadJarTask
import dev.matswuuu.sprukkit.extension.SprukkitExtension

plugins {
    id("org.springframework.boot") version "3.5.3"
    id("io.spring.dependency-management") version "1.1.7"
    id("dev.matswuuu.sprukkit.sprukkit-management") version "0.0.8"
}

apply {
    plugin("dev.matswuuu.sprukkit.sprukkit-management")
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

sprukkitManagement {
    type = SprukkitExtension.Type.PLUGIN
}

remote {
    hosts = setOf(
        Remote("dev", "new2b2t.dedi.c7x.dev")
    )
}

dependencies {
    implementation(project(":common"))
    implementation(project(":plugin"))

    compileOnly("ru.cristalix.core:bukkit-api:1.11.8")
    compileOnly("gg.cristalix:diamondpaper:1.2.50")
    implementation("gg.cristalix:wada:4.0.8")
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

afterEvaluate {
    tasks {
        withType(UploadJarTask::class.java).configureEach {
            remotePath = ext.get("${remoteName.get()}-outPath") as String
        }
    }
}