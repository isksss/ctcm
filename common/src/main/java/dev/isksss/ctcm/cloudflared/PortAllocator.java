package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

public final class PortAllocator {
    private PortAllocator() {
    }

    public static int allocateLocalPort() {
        try (ServerSocket socket = new ServerSocket(0, 0, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new CtcmException(ErrorCategory.CLOUDFLARED_START_FAILED, "Failed to allocate localhost port", e);
        }
    }

    public static void validatePort(int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid TCP port: " + port);
        }
    }
}
