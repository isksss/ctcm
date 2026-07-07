package dev.isksss.ctcm.fabric;

public enum ConnectionType {
    DIRECT("direct"),
    CLOUDFLARE("cloudflare");

    private final String serializedName;

    ConnectionType(String serializedName) {
        this.serializedName = serializedName;
    }

    public String serializedName() {
        return serializedName;
    }

    public static ConnectionType fromSerializedName(String value) {
        if (CLOUDFLARE.serializedName.equals(value)) {
            return CLOUDFLARE;
        }
        return DIRECT;
    }
}
