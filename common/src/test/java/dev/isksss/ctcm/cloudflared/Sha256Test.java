package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Sha256Test {
    @Test
    void hashesBytesAsLowercaseHex() {
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                Sha256.digestHex("hello".getBytes(StandardCharsets.UTF_8)));
    }
}
