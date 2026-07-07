package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlatformDetectorTest {
    @Test
    void detectsSupportedPlatforms() {
        assertEquals(PlatformKey.parse("windows-x64"), PlatformDetector.detect("Windows 11", "amd64"));
        assertEquals(PlatformKey.parse("linux-x64"), PlatformDetector.detect("Linux", "x86_64"));
        assertEquals(PlatformKey.parse("linux-arm64"), PlatformDetector.detect("Linux", "aarch64"));
        assertEquals(PlatformKey.parse("macos-arm64"), PlatformDetector.detect("Mac OS X", "arm64"));
    }

    @Test
    void mapsWindowsArm64ToX64Fallback() {
        assertEquals(PlatformKey.parse("windows-x64"), PlatformDetector.detect("Windows 11", "aarch64"));
    }

    @Test
    void rejectsUnsupportedPlatform() {
        assertThrows(CtcmException.class, () -> PlatformDetector.detect("Solaris", "sparc"));
    }
}
