package dev.isksss.ctcm.cloudflared;

public final class CtcmException extends RuntimeException {
    private final ErrorCategory category;

    public CtcmException(ErrorCategory category, String message) {
        super(message);
        this.category = category;
    }

    public CtcmException(ErrorCategory category, String message, Throwable cause) {
        super(message, cause);
        this.category = category;
    }

    public ErrorCategory category() {
        return category;
    }
}
