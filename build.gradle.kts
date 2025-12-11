plugins {
    java
    `java-library`
    `maven-publish`
}

allprojects {
    apply {
        plugin("java")
        plugin("java-library")
        plugin("maven-publish")
    }

    group = "dev.matswuuu.wada"
    version = "0.0.47"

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

    publishing {
        publications {
            create<MavenPublication>("project") {
                artifactId = "addons"
                groupId = project.group.toString()
                version = project.version.toString()
                artifact(project.tasks.named("jar"))
                artifact(tasks.named("sourcesJar"))
                artifact(tasks.named("javadocJar"))
            }
        }
        repositories {
            mavenLocal()
            maven {
                url = uri("https://repo.c7x.dev/repository/maven-releases")
                name = "c7x-releases"
                credentials {
                    username = getEnv("REPO_C7X_USERNAME", "C7X_USERNAME")
                    password = getEnv("REPO_C7X_PASSWORD", "C7X_PASSWORD")
                }
            }
        }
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

    throw IllegalArgumentException("No environment variable '$keys'")
}
