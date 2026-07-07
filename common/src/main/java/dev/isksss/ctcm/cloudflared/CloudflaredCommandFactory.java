package dev.isksss.ctcm.cloudflared;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public final class CloudflaredCommandFactory {
    public List<String> accessTcp(Path executable, String host, int localPort) {
        Objects.requireNonNull(executable, "executable");
        HostValidator.validateCloudflareHost(host);
        PortAllocator.validatePort(localPort);
        return List.of(
                executable.toString(),
                "access",
                "tcp",
                "--hostname",
                host,
                "--url",
                "localhost:" + localPort
        );
    }

    public List<String> accessLogin(Path executable, String host) {
        Objects.requireNonNull(executable, "executable");
        HostValidator.validateCloudflareHost(host);
        return List.of(executable.toString(), "access", "login", host);
    }
}
