package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogMaskerTest {
    @Test
    void masksSecretsAndAccessUrls() {
        String masked = LogMasker.mask("token=abc secret=def https://play.example.com/cdn-cgi/access/cli?token=abc");

        assertEquals("token=<redacted> secret=<redacted> <redacted-access-url>", masked);
    }
}
