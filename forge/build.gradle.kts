plugins {
    id("net.neoforged.moddev.legacyforge") version "2.0.141"
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

legacyForge {
    version = "1.20.1-47.4.20"
}

tasks.processResources {
    val modVersion = project.version.toString()
    inputs.property("version", modVersion)
    filesMatching("META-INF/mods.toml") {
        expand("version" to modVersion)
    }
}

dependencies {
    implementation(project(":common"))
    jarJar(project(":common"))
}
