import dev.matswuuu.bundler.BundleTask

plugins {
    alias(libs.plugins.advanced.bundler)
}

ext {
    set("sourcePath", "default-mod-bundle-${version}.jar")
    set("outputPath", "mods/wadaAddons.jar")
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

bundle {
    modName = "Wada Addons"
    mainClass = "dev.matswuuu.wada.WadaAddonsMod"
    author = "matswuuu"
    asyncModLoad = true
    modVersion = version.toString()

    annotateSerializedNames = true

    obfuscate = true
    shrink = true
    optimizationPasses = 10

    keepEntryPoint = true
    keepSyntheticMembers = false
    repairBrokenMembers = true
    keepFieldNames = true
    keepParameterNames = false

    adaptClassStrings = true
    allowAccessModification = true
    overloadAggressively = true

    dontWarn = listOf(
        "dev.xdark.feder.**",
        "gg.cristalix.enginex.render.util.GLUtils",
        "jakarta.**"
    )
    dontNote = listOf("jakarta.**")
}

dependencies {
    implementation(project(":common"))
    implementation("gg.cristalix:enginex:5.17.11")
    implementation("dev.matswuuu.wada:tutorial:1.0.0-SNAPSHOT")

    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testImplementation("com.google.code.gson:gson:2.10.1")
    // enginex provides clientapi as compile-only (the game client supplies it
    // at runtime), so tests that touch client types need it explicitly.
    testImplementation("ru.cristalix.client:clientapi:3.1.18")
}

tasks {
    named<BundleTask>("bundle") {
        platformJars.from(configurations.runtimeClasspath)
    }

    test {
        useJUnitPlatform()
    }

    check {
        dependsOn("lambdaBootstrapCheck")
    }

    compileJava {
        dependsOn("clean")
    }

    build {
        dependsOn(":common:jar")
        dependsOn("bundle")
        bundle.get()
    }

    jar {
        dependsOn(":common:jar")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveBaseName.set("default-mod")

        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }
}
