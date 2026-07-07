package dev.isksss.ctcm.cloudflared;

import java.net.URI;
import java.util.Objects;

public record CloudflaredAsset(
        PlatformKey platform,
        URI downloadUrl,
        String sha256,
        ArchiveType archiveType,
        String executablePath
) {
    public CloudflaredAsset {
        Objects.requireNonNull(platform, "platform");
        Objects.requireNonNull(downloadUrl, "downloadUrl");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(archiveType, "archiveType");
        Objects.requireNonNull(executablePath, "executablePath");
    }
}
