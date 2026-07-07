package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public final class RuntimeProcessLauncher implements ProcessLauncher {
    @Override
    public ProcessHandleRef start(List<String> command) throws IOException {
        Objects.requireNonNull(command, "command");
        if (command.isEmpty()) {
            throw new IllegalArgumentException("command must not be empty");
        }
        Process process = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .start();
        return new RuntimeProcessHandleRef(process);
    }
}
