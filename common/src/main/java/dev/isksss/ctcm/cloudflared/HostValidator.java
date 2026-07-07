package dev.isksss.ctcm.cloudflared;

import java.util.Locale;
import java.util.regex.Pattern;

public final class HostValidator {
    private static final Pattern LABEL = Pattern.compile("[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?");

    private HostValidator() {
    }

    public static String validateCloudflareHost(String host) {
        if (host == null || host.isBlank()) {
            throw invalid(host);
        }
        if (!host.equals(host.strip()) || host.contains(":") || host.contains("/") || host.contains("\\") || host.contains(" ")) {
            throw invalid(host);
        }
        if (!host.chars().allMatch(ch -> ch > 0x20 && ch < 0x7f)) {
            throw invalid(host);
        }
        String normalized = host.toLowerCase(Locale.ROOT);
        if (normalized.equals("localhost") || normalized.endsWith(".localhost") || isIpv4(normalized) || normalized.contains("..")) {
            throw invalid(host);
        }
        String[] labels = normalized.split("\\.");
        if (labels.length < 2) {
            throw invalid(host);
        }
        for (String label : labels) {
            if (!LABEL.matcher(label).matches()) {
                throw invalid(host);
            }
        }
        return normalized;
    }

    private static boolean isIpv4(String host) {
        String[] parts = host.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            try {
                int value = Integer.parseInt(part);
                if (value < 0 || value > 255) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    private static CtcmException invalid(String host) {
        return new CtcmException(ErrorCategory.MANIFEST_ERROR, "Invalid Cloudflare Tunnel host: " + host);
    }
}
