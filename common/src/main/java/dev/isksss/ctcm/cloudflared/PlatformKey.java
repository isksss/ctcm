package dev.isksss.ctcm.cloudflared;

import java.util.Locale;
import java.util.Objects;

public record PlatformKey(PlatformOs os, PlatformArch arch) {
    public PlatformKey {
        Objects.requireNonNull(os, "os");
        Objects.requireNonNull(arch, "arch");
    }

    public String key() {
        return os.key() + "-" + archKey();
    }

    private String archKey() {
        return switch (arch) {
            case X64 -> "x64";
            case ARM64 -> "arm64";
        };
    }

    public static PlatformKey parse(String value) {
        String normalized = Objects.requireNonNull(value, "value").toLowerCase(Locale.ROOT);
        String[] parts = normalized.split("-");
        if (parts.length != 2) {
            throw new CtcmException(ErrorCategory.MANIFEST_ERROR, "Invalid platform key: " + value);
        }
        PlatformOs os = PlatformOs.parse(parts[0]);
        PlatformArch arch = switch (parts[1]) {
            case "x64" -> PlatformArch.X64;
            case "arm64" -> PlatformArch.ARM64;
            default -> throw new CtcmException(ErrorCategory.MANIFEST_ERROR, "Invalid platform arch: " + value);
        };
        return new PlatformKey(os, arch);
    }
}
