//import dev.matswuuu.sprukkit.extension.SprukkitRemoteExtension.Remote
//import dev.matswuuu.sprukkit.task.UploadDependenciesTask
//import dev.matswuuu.sprukkit.task.UploadJarTask
//import dev.matswuuu.sprukkit.extension.SprukkitExtension
//
//plugins {
//    id("gg.cristalix.bundler") version "6.0.7"
//    id("dev.matswuuu.sprukkit.sprukkit-management") version "0.0.8"
//}
//
//apply {
//    plugin("gg.cristalix.bundler")
//    plugin("dev.matswuuu.sprukkit.sprukkit-management")
//}
//
//ext {
//    set("dev-outPath", "test/mods")
//    set("fileName", "mod-bundle-${version}.jar")
//}
//
//sprukkitManagement {
//    type = SprukkitExtension.Type.MOD
//}
//
//remote {
//    hosts = setOf(
//        Remote("dev", "new2b2t.dedi.c7x.dev")
//    )
//}

dependencies {
    implementation(project(":common"))
    implementation("ru.cristalix:enginex:4.12.3")
    implementation("gg.cristalix:particle-system:1.4.6")
}
//
//tasks {
//    bundle {
//        modName = "Wada Addons"
//        mainClass = "dev.matswuuu.wada.WadaAddonsMod"
//        author = "matswuuu"
//        asyncModLoad = true
//        modVersion = version.toString()
//    }
//
//    build {
//        bundle.get()
//    }
//
//    jar {
//        dependsOn(":common:jar")
//
//        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
//        from(configurations.runtimeClasspath.get().map {
//            if (it.isDirectory) it else zipTree(it)
//        })
//    }
//
//    compileJava {
//        options.compilerArgs.add("-Xlint:unchecked")
//        options.compilerArgs.add("-Xlint:deprecation")
//    }
//}
//
//afterEvaluate {
//    tasks {
//        withType(UploadJarTask::class.java).configureEach {
//            remotePath = ext.get("${remoteName.get()}-outPath") as String
//        }
//    }
//}
