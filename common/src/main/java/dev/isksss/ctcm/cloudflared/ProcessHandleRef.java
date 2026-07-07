package dev.isksss.ctcm.cloudflared;

public interface ProcessHandleRef extends AutoCloseable {
    boolean isAlive();

    int exitCode();

    void terminate();

    @Override
    default void close() {
        terminate();
    }
}
