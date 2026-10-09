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
    implementation("gg.cristalix:enginex:5.16.11")
    implementation("dev.matswuuu.wada:tutorial:0.0.1")
}

tasks {
    named<BundleTask>("bundle") {
        platformJars.from(configurations.runtimeClasspath)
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
