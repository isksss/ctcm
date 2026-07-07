package dev.isksss.ctcm.cloudflared;

import java.nio.file.Path;
import java.util.Objects;

public final class ConfigPaths {
    private final Path minecraftDirectory;

    public ConfigPaths(Path minecraftDirectory) {
        this.minecraftDirectory = Objects.requireNonNull(minecraftDirectory, "minecraftDirectory");
    }

    public Path configDirectory() {
        return minecraftDirectory.resolve("config").resolve("ctcm");
    }

    public Path binDirectory(String cloudflaredVersion, PlatformKey platform) {
        Objects.requireNonNull(cloudflaredVersion, "cloudflaredVersion");
        Objects.requireNonNull(platform, "platform");
        return configDirectory().resolve("bin").resolve(cloudflaredVersion).resolve(platform.key());
    }

    public Path logDirectory() {
        return configDirectory().resolve("logs");
    }

    public Path logFile() {
        return logDirectory().resolve("ctcm.log");
    }
}
