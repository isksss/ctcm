package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class ProcessReadyWaiter {
    private final Clock clock;
    private final Duration pollInterval;

    public ProcessReadyWaiter() {
        this(Clock.systemUTC(), Duration.ofMillis(50));
    }

    ProcessReadyWaiter(Clock clock, Duration pollInterval) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.pollInterval = Objects.requireNonNull(pollInterval, "pollInterval");
    }

    public void waitUntilLocalPortReady(ProcessHandleRef process, int port, Duration timeout) {
        Objects.requireNonNull(process, "process");
        Objects.requireNonNull(timeout, "timeout");
        PortAllocator.validatePort(port);
        Instant deadline = clock.instant().plus(timeout);
        while (clock.instant().isBefore(deadline)) {
            if (!process.isAlive()) {
                throw new CtcmException(ErrorCategory.PROCESS_EXITED, "cloudflared exited before tunnel became ready");
            }
            if (canConnect(port)) {
                return;
            }
            sleep();
        }
        throw new CtcmException(ErrorCategory.TUNNEL_READY_TIMEOUT, "Timed out waiting for cloudflared tunnel");
    }

    private static boolean canConnect(int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 100);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private void sleep() {
        try {
            Thread.sleep(pollInterval.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CtcmException(ErrorCategory.TUNNEL_READY_TIMEOUT, "Interrupted while waiting for tunnel", e);
        }
    }
}
