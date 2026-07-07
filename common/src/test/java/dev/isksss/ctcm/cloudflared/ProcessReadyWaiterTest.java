package dev.isksss.ctcm.cloudflared;

import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProcessReadyWaiterTest {
    @Test
    void returnsWhenLocalPortAcceptsConnections() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0, 0, InetAddress.getLoopbackAddress())) {
            ProcessHandleRef process = new FakeProcess(true);

            assertDoesNotThrow(() -> new ProcessReadyWaiter()
                    .waitUntilLocalPortReady(process, serverSocket.getLocalPort(), Duration.ofSeconds(1)));
        }
    }

    @Test
    void classifiesProcessExitBeforeReady() {
        CtcmException exception = assertThrows(CtcmException.class, () -> new ProcessReadyWaiter()
                .waitUntilLocalPortReady(new FakeProcess(false), 65535, Duration.ofSeconds(1)));

        assertEquals(ErrorCategory.PROCESS_EXITED, exception.category());
    }

    private record FakeProcess(boolean alive) implements ProcessHandleRef {
        @Override
        public boolean isAlive() {
            return alive;
        }

        @Override
        public int exitCode() {
            return alive ? Integer.MIN_VALUE : 1;
        }

        @Override
        public void terminate() {
        }
    }
}
