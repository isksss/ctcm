package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PortAllocatorTest {
    @Test
    void allocatesLocalPort() throws IOException {
        int port = PortAllocator.allocateLocalPort();

        assertTrue(port > 0);
        assertTrue(port <= 65535);

        try (ServerSocket ignored = new ServerSocket(port, 0, InetAddress.getLoopbackAddress())) {
            assertTrue(ignored.isBound());
        }
    }
}
