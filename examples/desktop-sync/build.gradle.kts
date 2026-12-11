import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    application
    kotlin("jvm") version "2.3.20"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.7.3")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    sourceSets.main {
        // Compile the same sync engine used by Android, desktop and the browser lab.
        kotlin.srcDir("../../packages/opencanvas-core/src/commonMain/kotlin/com/opencanvas/core/sync")
    }
}

application {
    mainClass.set("example.opencanvas.DesktopSyncKt")
}

tasks.named<JavaExec>("run") {
    workingDir(rootDir.resolve("../.."))
}
