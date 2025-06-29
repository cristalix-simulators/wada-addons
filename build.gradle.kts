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
    version = "0.0.14"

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
                username = System.getenv("REPO_C7X_USERNAME") ?: System.getenv("C7X_USERNAME")
                password = System.getenv("REPO_C7X_PASSWORD") ?: System.getenv("C7X_PASSWORD")
            }
        }
    }

    dependencies {
        compileOnly("org.jetbrains:annotations:26.0.2")
        compileOnly(rootProject.libs.lombok)
        annotationProcessor(rootProject.libs.lombok)
    }

    tasks {
        compileJava {
            options.compilerArgs.add("-Xlint:-options")
        }

        publishing {
            publications {
                create<MavenPublication>("project") {
                    artifactId = "addons"
                    groupId = project.group.toString()
                    version = project.version.toString()
                    from(project.components["java"])
                }
            }
            repositories {
                mavenLocal()
                maven {
                    url = uri("https://repo.c7x.dev/repository/maven-releases")
                    name = "c7x-releases"
                    credentials {
                        username = System.getenv("REPO_C7X_USERNAME") ?: System.getenv("C7X_USERNAME")
                        password = System.getenv("REPO_C7X_PASSWORD") ?: System.getenv("C7X_PASSWORD")
                    }
                }
            }
        }
    }
}