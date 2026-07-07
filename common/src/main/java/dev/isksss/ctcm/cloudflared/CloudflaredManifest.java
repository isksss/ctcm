package dev.isksss.ctcm.cloudflared;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record CloudflaredManifest(String version, List<CloudflaredAsset> assets) {
    public CloudflaredManifest {
        Objects.requireNonNull(version, "version");
        assets = List.copyOf(Objects.requireNonNull(assets, "assets"));
    }

    public CloudflaredAsset assetFor(PlatformKey platform) {
        return findAsset(platform)
                .orElseThrow(() -> new CtcmException(
                        ErrorCategory.UNSUPPORTED_PLATFORM,
                        "Unsupported platform: " + platform.key()
                ));
    }

    public Optional<CloudflaredAsset> findAsset(PlatformKey platform) {
        Objects.requireNonNull(platform, "platform");
        return assets.stream()
                .filter(asset -> asset.platform().equals(platform))
                .findFirst();
    }
}
