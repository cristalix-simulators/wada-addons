import dev.matswuuu.sprukkit.extension.SprukkitRemoteExtension.Remote
import dev.matswuuu.sprukkit.task.UploadJarTask
import dev.matswuuu.sprukkit.extension.SprukkitExtension
import gg.cristalix.bundler.BundleExtension

plugins {
    id("gg.cristalix.bundler") version "6.0.7"
    id("dev.matswuuu.sprukkit.sprukkit-management") version "0.0.8"
}

apply {
    plugin("gg.cristalix.bundler")
    plugin("dev.matswuuu.sprukkit.sprukkit-management")
}

ext {
    set("dev-outPath", "test/mods")
    set("fileName", "default-mod-bundle-${version}.jar")
}

sprukkitManagement {
    type = SprukkitExtension.Type.MOD
}

remote {
    hosts = setOf(
        Remote("dev", "new2b2t.dedi.c7x.dev")
    )
}

bundle {
    modName = "Wada Addons"
    mainClass = "dev.matswuuu.wada.WadaAddonsMod"
    author = "matswuuu"
    asyncModLoad = true
    modVersion = version.toString()
}

dependencies {
    implementation(project(":common"))
    implementation("gg.cristalix:enginex:5.5.10")
    implementation("gg.cristalix:particle-system:2.0.4")
    implementation("dev.matswuuu.wada:tutorial:0.0.1")
}

tasks {
    register("buildDefault") {
        group = "build"

        val jarFile = layout.buildDirectory.file("libs/default-mod-bundle-$version.jar")
        outputs.file(jarFile)

        doFirst {
            project.extensions.configure(BundleExtension::class.java) {
                persistent = false
            }
        }
        finalizedBy("build")
    }

    register("buildPersistent") {
        group = "build"

        val jarFile = layout.buildDirectory.file("libs/persistent-mod-bundle-$version.jar")
        outputs.file(jarFile)

        doFirst {
            project.extensions.configure(BundleExtension::class.java) {
                persistent = true
            }
        }
        finalizedBy("build")
    }

    build {
        bundle.get()
    }

    jar {
        dependsOn(":common:jar")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveBaseName.set(
            providers.provider {
                if (project.extensions.getByType<BundleExtension>().persistent.get()) "persistent-mod" else "default-mod"
            }
        )

        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }

    compileJava {
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
    }
}

afterEvaluate {
    tasks {
        withType(UploadJarTask::class.java).configureEach {
            remotePath = ext.get("${remoteName.get()}-outPath") as String
        }
    }
}
