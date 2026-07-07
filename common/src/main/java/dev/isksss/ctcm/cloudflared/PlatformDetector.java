package dev.isksss.ctcm.cloudflared;

import java.util.Locale;
import java.util.Map;

public final class PlatformDetector {
    private PlatformDetector() {
    }

    public static PlatformKey detectCurrent() {
        return detect(System.getProperty("os.name"), System.getProperty("os.arch"));
    }

    public static PlatformKey detect(String osName, String osArch) {
        PlatformOs os = detectOs(osName);
        PlatformArch arch = detectArch(osArch);
        if (os == PlatformOs.WINDOWS && arch == PlatformArch.ARM64) {
            return new PlatformKey(PlatformOs.WINDOWS, PlatformArch.X64);
        }
        return new PlatformKey(os, arch);
    }

    static PlatformOs detectOs(String osName) {
        String value = normalize(osName);
        if (value.contains("win")) {
            return PlatformOs.WINDOWS;
        }
        if (value.contains("mac") || value.contains("darwin")) {
            return PlatformOs.MACOS;
        }
        if (value.contains("linux")) {
            return PlatformOs.LINUX;
        }
        throw new CtcmException(ErrorCategory.UNSUPPORTED_PLATFORM, "Unsupported OS: " + osName);
    }

    static PlatformArch detectArch(String osArch) {
        String value = normalize(osArch);
        Map<String, PlatformArch> aliases = Map.of(
                "amd64", PlatformArch.X64,
                "x86_64", PlatformArch.X64,
                "aarch64", PlatformArch.ARM64,
                "arm64", PlatformArch.ARM64
        );
        PlatformArch arch = aliases.get(value);
        if (arch == null) {
            throw new CtcmException(ErrorCategory.UNSUPPORTED_PLATFORM, "Unsupported CPU architecture: " + osArch);
        }
        return arch;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
    }
}
