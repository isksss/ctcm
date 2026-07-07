package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CloudflaredManifestLoaderTest {
    @Test
    void loadsDefaultManifest() {
        CloudflaredManifest manifest = new CloudflaredManifestLoader().loadDefault();

        assertEquals("2026.6.1", manifest.version());
        assertEquals(5, manifest.assets().size());
        assertTrue(manifest.findAsset(PlatformKey.parse("windows-x64")).isPresent());
        assertTrue(manifest.findAsset(PlatformKey.parse("linux-x64")).isPresent());
        assertTrue(manifest.findAsset(PlatformKey.parse("linux-arm64")).isPresent());
        assertTrue(manifest.findAsset(PlatformKey.parse("macos-x64")).isPresent());
        assertTrue(manifest.findAsset(PlatformKey.parse("macos-arm64")).isPresent());
    }
}
