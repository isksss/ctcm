package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigPathsTest {
    @Test
    void buildsConfigBinAndLogPaths() {
        ConfigPaths paths = new ConfigPaths(Path.of(".minecraft"));

        assertEquals(Path.of(".minecraft/config/ctcm"), paths.configDirectory());
        assertEquals(Path.of(".minecraft/config/ctcm/bin/2026.6.1/linux-x64"),
                paths.binDirectory("2026.6.1", PlatformKey.parse("linux-x64")));
        assertEquals(Path.of(".minecraft/config/ctcm/logs/ctcm.log"), paths.logFile());
    }
}
