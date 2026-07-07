package dev.isksss.ctcm.cloudflared;

import java.util.concurrent.TimeUnit;

final class RuntimeProcessHandleRef implements ProcessHandleRef {
    private final Process process;

    RuntimeProcessHandleRef(Process process) {
        this.process = process;
    }

    @Override
    public boolean isAlive() {
        return process.isAlive();
    }

    @Override
    public int exitCode() {
        return process.isAlive() ? Integer.MIN_VALUE : process.exitValue();
    }

    @Override
    public void terminate() {
        process.destroy();
        try {
            if (!process.waitFor(2, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
        }
    }
}
