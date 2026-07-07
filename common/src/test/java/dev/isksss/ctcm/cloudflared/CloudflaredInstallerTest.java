package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CloudflaredInstallerTest {
    @TempDir
    Path tempDir;

    @Test
    void installsRawAssetWhenSha256Matches() throws Exception {
        byte[] content = "cloudflared".getBytes(StandardCharsets.UTF_8);
        CloudflaredAsset asset = new CloudflaredAsset(
                PlatformKey.parse("windows-x64"),
                URI.create("https://example.com/cloudflared.exe"),
                Sha256.digestHex(content),
                ArchiveType.RAW,
                "cloudflared.exe"
        );

        Path installed = new CloudflaredInstaller((source, destination) -> Files.write(destination, content))
                .install(asset, tempDir);

        assertEquals(tempDir.resolve("cloudflared.exe"), installed);
        assertEquals("cloudflared", Files.readString(installed));
    }

    @Test
    void rejectsRawAssetWhenSha256Mismatches() {
        byte[] content = "tampered".getBytes(StandardCharsets.UTF_8);
        CloudflaredAsset asset = new CloudflaredAsset(
                PlatformKey.parse("windows-x64"),
                URI.create("https://example.com/cloudflared.exe"),
                "0000000000000000000000000000000000000000000000000000000000000000",
                ArchiveType.RAW,
                "cloudflared.exe"
        );

        CtcmException exception = assertThrows(CtcmException.class, () ->
                new CloudflaredInstaller((source, destination) -> Files.write(destination, content))
                        .install(asset, tempDir));

        assertEquals(ErrorCategory.SHA256_MISMATCH, exception.category());
        assertTrue(Files.notExists(tempDir.resolve("cloudflared.exe")));
    }
}
