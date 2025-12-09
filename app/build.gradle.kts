/*
 * Clean working Gradle Kotlin DSL configuration
 * for a single-module Kotlin JVM app using:
 * - Coroutines
 * - Ktor HTTP Client
 * - Kotlinx Serialization JSON
 */

 plugins {
    // Kotlin/JVM plugin (from version catalog)
    alias(libs.plugins.kotlin.jvm)

    // Required for kotlinx.serialization JSON
    kotlin("plugin.serialization") version "1.9.24"

    // Application plugin for running `./gradlew run`
    application
}

repositories {
    mavenCentral()
}

dependencies {
    // Coroutines for async tasks & concurrency
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")

    // Ktor HTTP client
    val ktorVersion = "3.3.3"
    implementation("io.ktor:ktor-client-core:$ktorVersion")
    implementation("io.ktor:ktor-client-cio:$ktorVersion")
    implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")

    // kotlinx.serialization JSON
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")

    // Tests
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation(libs.junit.jupiter.engine)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Fix Cursor IntelliSense issues by declaring toolchain explicitly
kotlin {
    jvmToolchain(17)
}

application {
    // Your Kotlin main function
    mainClass = "parallel.jokefetcher.MainKt"
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
