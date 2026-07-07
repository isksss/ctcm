package dev.isksss.ctcm.cloudflared;

import java.util.regex.Pattern;

public final class LogMasker {
    private static final Pattern TOKEN_LIKE = Pattern.compile("(?i)(token|cookie|secret|password|key)=([^\\s&]+)");
    private static final Pattern CF_ACCESS_PATH = Pattern.compile("https?://[^\\s]+/cdn-cgi/access/[^\\s]+");

    private LogMasker() {
    }

    public static String mask(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String masked = TOKEN_LIKE.matcher(text).replaceAll("$1=<redacted>");
        return CF_ACCESS_PATH.matcher(masked).replaceAll("<redacted-access-url>");
    }
}
