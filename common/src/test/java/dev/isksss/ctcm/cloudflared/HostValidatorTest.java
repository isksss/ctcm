package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HostValidatorTest {
    @Test
    void acceptsAsciiDnsHostname() {
        assertEquals("play.example.com", HostValidator.validateCloudflareHost("Play.Example.COM"));
    }

    @Test
    void rejectsUnsupportedHostForms() {
        assertInvalid("play.example.com:25565");
        assertInvalid("https://play.example.com");
        assertInvalid("play.example.com/path");
        assertInvalid("play example.com");
        assertInvalid("127.0.0.1");
        assertInvalid("localhost");
        assertInvalid("minecraft");
        assertInvalid("例.example.com");
    }

    private static void assertInvalid(String host) {
        assertThrows(CtcmException.class, () -> HostValidator.validateCloudflareHost(host));
    }
}
