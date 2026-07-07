package dev.isksss.ctcm.cloudflared;

public enum PlatformOs {
    WINDOWS("windows"),
    LINUX("linux"),
    MACOS("macos");

    private final String key;

    PlatformOs(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public static PlatformOs parse(String value) {
        for (PlatformOs os : values()) {
            if (os.key.equals(value)) {
                return os;
            }
        }
        throw new CtcmException(ErrorCategory.MANIFEST_ERROR, "Invalid platform OS: " + value);
    }
}
