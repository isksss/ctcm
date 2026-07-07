group = "dev.isksss"
version = providers.gradleProperty("mod_version").orElse("0.1.0-SNAPSHOT").get()

subprojects {
    group = rootProject.group
    version = rootProject.version
}
