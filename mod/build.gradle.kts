import gg.cristalix.bundler.BundlerTask
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.ow2.asm:asm:9.7")
    }
}

plugins {
    id("gg.cristalix.bundler") version "6.1.4"
}

apply {
    plugin("gg.cristalix.bundler")
}

java {
    targetCompatibility = JavaVersion.VERSION_1_8
    sourceCompatibility = JavaVersion.VERSION_1_8
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

ext {
    set("sourcePath", "default-mod-bundle-${version}.jar")
    set("outputPath", "mods/wadaAddons.jar")
}

bundle {
    modName = "Wada Addons"
    mainClass = "dev.matswuuu.wada.WadaAddonsMod"
    author = "matswuuu"
    asyncModLoad = true
    modVersion = version.toString()
    shrink = true
}

dependencies {
    implementation(project(":common"))
    implementation("gg.cristalix:enginex:5.16.11")
    implementation("dev.matswuuu.wada:tutorial:0.0.1")
}

val snapshotBuild = version.toString().contains("SNAPSHOT", ignoreCase = true)
val proguardReportsDir = layout.buildDirectory.dir("reports/proguard")
val bundleConfig = projectDir.resolve("bundle.pro")
val releaseConfig = projectDir.resolve("release.pro")

// ProGuard only trims debug attributes during its obfuscation pass, which we
// keep disabled, so LineNumberTable/LocalVariableTable are stripped afterwards.
fun stripDebugAttributes(bytes: ByteArray): ByteArray {
    val reader = ClassReader(bytes)
    val writer = ClassWriter(reader, 0)
    reader.accept(object : ClassVisitor(Opcodes.ASM9, writer) {
        override fun visitMethod(
            access: Int,
            name: String?,
            descriptor: String?,
            signature: String?,
            exceptions: Array<out String>?
        ): MethodVisitor {
            val delegate = super.visitMethod(access, name, descriptor, signature, exceptions)
            return object : MethodVisitor(Opcodes.ASM9, delegate) {
                override fun visitLineNumber(line: Int, start: org.objectweb.asm.Label) = Unit
                override fun visitLocalVariable(
                    name: String?, descriptor: String?, signature: String?,
                    start: org.objectweb.asm.Label, end: org.objectweb.asm.Label, index: Int
                ) = Unit
            }
        }
    }, 0)
    return writer.toByteArray()
}

tasks {
    build {
        dependsOn("bundle", "stripBundleDebugInfo")
        bundle.get()
    }

    register("stripBundleDebugInfo") {
        group = "build"
        description = "Strips debug attributes from the bundled mod jar for release builds."
        dependsOn("bundle")
        onlyIf { !snapshotBuild }

        val jarFile = layout.buildDirectory.file("libs/default-mod-bundle-${version}.jar")
        inputs.file(jarFile)
        outputs.file(jarFile)

        doLast {
            val jar = jarFile.get().asFile
            val tmp = File.createTempFile(jar.nameWithoutExtension, ".jar", jar.parentFile)
            ZipInputStream(jar.inputStream().buffered()).use { input ->
                ZipOutputStream(tmp.outputStream().buffered()).use { output ->
                    var entry = input.nextEntry
                    while (entry != null) {
                        val bytes = input.readBytes()
                        val stripped = if (entry.name.endsWith(".class")) stripDebugAttributes(bytes) else bytes
                        val copy = ZipEntry(entry.name).apply { time = entry.time }
                        output.putNextEntry(copy)
                        output.write(stripped)
                        output.closeEntry()
                        entry = input.nextEntry
                    }
                }
            }
            tmp.copyTo(jar, overwrite = true)
            tmp.delete()
        }
    }

    named("bundle", BundlerTask::class) {
        configuration(bundleConfig)
        if (!snapshotBuild) {
            configuration(releaseConfig)
        }

        val reportsDir = proguardReportsDir.get().asFile.apply { mkdirs() }
        printusage(reportsDir.resolve("usage.txt"))
        printseeds(reportsDir.resolve("seeds.txt"))
    }

    jar {
        dependsOn(":common:jar")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        archiveBaseName.set("default-mod")

        from(configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        })
    }

    compileJava {
        options.compilerArgs.add("-Xlint:unchecked")
        options.compilerArgs.add("-Xlint:deprecation")
    }
}
