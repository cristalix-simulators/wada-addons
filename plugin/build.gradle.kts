java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

dependencies {
    implementation(project(":common"))

    implementation("jakarta.validation:jakarta.validation-api:3.1.1")
    implementation("org.hibernate.validator:hibernate-validator:9.1.3.Final")

    compileOnly("gg.cristalix:wada:4.17.0")
    compileOnly("gg.cristalix:diamondpaper:1.2.50")
    compileOnly("ru.cristalix.core:bukkit-api:1.11.8")
    compileOnly("org.jetbrains:annotations:26.0.2")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testImplementation("org.mockito:mockito-core:5.14.2")
    testImplementation("org.mockito:mockito-junit-jupiter:5.14.2")
    testImplementation("org.glassfish:jakarta.el:4.0.2")
    testImplementation("gg.cristalix:wada:4.17.0")
    testImplementation("gg.cristalix:diamondpaper:1.2.50")
    testImplementation("ru.cristalix.core:bukkit-api:1.11.8") {
        exclude(group = "ru.cristalix.core", module = "custom-blocks")
    }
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
            val repo = if (version.toString().contains("SNAPSHOT")) "maven-snapshots" else "maven-releases"
            url = uri("https://repo.c7x.dev/repository/$repo")
            name = "cristalix"
            credentials {
                username = getValue("REPO_USERNAME")
                password = getValue("REPO_PASSWORD")
            }
        }
    }
}

tasks {
    test {
        useJUnitPlatform()
        systemProperty("net.bytebuddy.experimental", "true")
    }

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

fun getValue(key: String): String {
    return providers.gradleProperty(key)
        .map { it.split(",") }.get()
        .firstNotNullOfOrNull {
                key -> System.getenv(key) ?: findProperty(key) as? String
        } ?: throw IllegalArgumentException("Value not found for keys: keys")
}
