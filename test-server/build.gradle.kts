//import dev.matswuuu.sprukkit.extension.SprukkitRemoteExtension.Remote
//import dev.matswuuu.sprukkit.task.UploadDependenciesTask
//import dev.matswuuu.sprukkit.task.UploadJarTask
//import dev.matswuuu.sprukkit.extension.SprukkitExtension
//
//plugins {
//    id("org.springframework.boot") version "3.4.5"
//    id("io.spring.dependency-management") version "1.1.6"
//    id("dev.matswuuu.sprukkit.sprukkit-management") version "0.0.8"
//}
//
//apply {
//    plugin("dev.matswuuu.sprukkit.sprukkit-management")
//}
//
//java {
//    targetCompatibility = JavaVersion.VERSION_21
//    sourceCompatibility = JavaVersion.VERSION_21
//    toolchain {
//        languageVersion = JavaLanguageVersion.of(21)
//    }
//}
//
//ext {
//    set("dev-outPath", "test/plugins")
//    set("fileName", "${rootProject.name}-plugin-${version}.jar")
//}
//
//sprukkitManagement {
//    type = SprukkitExtension.Type.PLUGIN
//}
//
//remote {
//    hosts = setOf(
//        Remote("dev", "new2b2t.dedi.c7x.dev")
//    )
//}
//
//dependencies {
//    implementation("dev.matswuuu.sprukkit:sprukkit-plugin:0.0.8")
//    implementation("ru.cristalix.core:unsafe:1.4.9")
//    implementation("ru.cristalix.core:custom-blocks:1.4.8")
//    implementation("ru.cristalix.core:common:1.1.10")
//    implementation("ru.cristalix.core:public:1.5.7")
//    implementation("ru.cristalix.core:brigadier:1.4.9")
//}
//
//tasks {
//    bootJar {
//        enabled = false
//    }
//
//    compileJava {
//        options.compilerArgs.add("--enable-preview")
//    }
//
//    jar {
//        dependsOn(":common:jar")
//
//        from(
//            configurations.runtimeClasspath.get()
//                .map { if (it.isDirectory) it else zipTree(it) }
//        )
//
//        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
//        archiveFileName = project.ext.get("fileName") as String
//    }
//}
//
//afterEvaluate {
//    tasks {
//        withType(UploadJarTask::class.java).configureEach {
//            remotePath = ext.get("${remoteName.get()}-outPath") as String
//        }
//        withType(UploadDependenciesTask::class.java).configureEach {
//            remotePath = "test/libs"
//            exclude = setOf(
//                "log4j-slf4j2-impl", // Prefer logback
//                "snakeyaml", // Paper uses older version
//                "paper", // Avoid duplication
//            )
//        }
//    }
//}