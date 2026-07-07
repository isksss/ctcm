package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CloudflaredCommandFactoryTest {
    private final CloudflaredCommandFactory factory = new CloudflaredCommandFactory();

    @Test
    void buildsAccessTcpCommand() {
        List<String> command = factory.accessTcp(Path.of("/bin/cloudflared"), "Play.Example.COM", 25565);

        assertEquals(List.of(
                "/bin/cloudflared",
                "access",
                "tcp",
                "--hostname",
                "Play.Example.COM",
                "--url",
                "localhost:25565"
        ), command);
    }

    @Test
    void buildsAccessLoginCommand() {
        List<String> command = factory.accessLogin(Path.of("cloudflared.exe"), "play.example.com");

        assertEquals(List.of("cloudflared.exe", "access", "login", "play.example.com"), command);
    }
}
