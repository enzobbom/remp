// Setup shared by every Java project in REMP (ADR-037).

import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    id("com.diffplug.spotless")
}

group = "io.github.enzobbom.remp"

val libs = versionCatalogs.named("libs")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    // The Spring Boot platform aligns library versions across all projects, including contracts,
    // so that Edge and Central serialize the contracts with the same Jackson version (ADR-033).
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))

    testImplementation(libs.findLibrary("junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// Mechanical checks only. Layout follows the engineering standards' Java code style, which
// common Java formatters would rewrite, so no layout formatter is applied.
spotless {
    java {
        target("src/*/java/**/*.java")
        removeUnusedImports()
        forbidWildcardImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}
