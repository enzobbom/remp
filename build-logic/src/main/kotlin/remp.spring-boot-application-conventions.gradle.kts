// Setup shared by the Spring Boot applications: Edge, Central, and the Demo UI (ADR-037).

plugins {
    id("remp.java-conventions")
    id("org.springframework.boot")
}

val libs = versionCatalogs.named("libs")

dependencies {
    implementation(platform(libs.findLibrary("spring-modulith-bom").get()))
    implementation(libs.findLibrary("spring-modulith-starter-core").get())

    testImplementation(libs.findLibrary("spring-boot-starter-test").get())
    testImplementation(libs.findLibrary("spring-modulith-starter-test").get())
}
