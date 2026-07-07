plugins {
    id("net.neoforged.moddev") version "2.0.141"
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 25
}

neoForge {
    version = "26.1.2.78"
}

tasks.processResources {
    val modVersion = project.version.toString()
    inputs.property("version", modVersion)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to modVersion)
    }
}

dependencies {
    implementation(project(":common"))
    jarJar(project(":common"))
}
