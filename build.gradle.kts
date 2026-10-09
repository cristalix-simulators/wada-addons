plugins {
    java
    `java-library`
    `maven-publish`
    id("org.hidetake.ssh") version "2.12.0"
}

allprojects {
    apply {
        plugin("java")
        plugin("java-library")
        plugin("maven-publish")
        from("${rootProject.projectDir}/deployment.gradle")
    }

    group = "dev.matswuuu.wada"
    version = "0.0.59-SNAPSHOT"

    java {
        withSourcesJar()
        withJavadocJar()
        targetCompatibility = JavaVersion.VERSION_1_8
        sourceCompatibility = JavaVersion.VERSION_1_8
        toolchain {
            languageVersion = JavaLanguageVersion.of(8)
        }
    }

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://repo.c7x.dev/repository/maven-public")
            credentials {
                username = getEnv("REPO_C7X_USERNAME", "C7X_USERNAME")
                password = getEnv("REPO_C7X_PASSWORD", "C7X_PASSWORD")
            }
        }
    }

    dependencies {
        compileOnly("org.jetbrains:annotations:26.0.2")
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }

    tasks {
        withType<Javadoc> {
            isFailOnError = false
        }

        compileJava {
            options.compilerArgs.add("-Xlint:-options")
        }
    }
}

fun getEnv(vararg keys: String): String {
    for (key in keys) {
        var value = System.getenv(key)
        if (value != null) return value
        value = findProperty(key) as String?
        if (value != null) return value
    }

    throw IllegalArgumentException("No environment variable '${keys.contentToString()}'")
}
