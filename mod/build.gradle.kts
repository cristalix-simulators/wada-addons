plugins {
    id("gg.cristalix.bundler") version "6.0.7"
}

apply {
    plugin("gg.cristalix.bundler")
}
    
ext {
    set("dev-outPath", "test/mods")
    set("fileName", "mod-bundle-${version}.jar")
}

dependencies {
    implementation(project(":common"))
    implementation("gg.cristalix:enginex:5.0.1")
    implementation("gg.cristalix:particle-system:2.0.0")
}

tasks {
    bundle {
        modName = "Wada Addons"
        mainClass = "dev.matswuuu.wada.WadaAddonsMod"
        author = "matswuuu"
        asyncModLoad = true
        modVersion = version.toString()
    }

    build {
        bundle.get()
    }

    jar {
        dependsOn(":common:jar")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }

    compileJava {
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
    }
}
//
//afterEvaluate {
//    tasks {
//        withType(UploadJarTask::class.java).configureEach {
//            remotePath = ext.get("${remoteName.get()}-outPath") as String
//        }
//    }
//}
