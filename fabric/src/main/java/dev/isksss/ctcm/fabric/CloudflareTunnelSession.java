package dev.isksss.ctcm.fabric;

import dev.isksss.ctcm.cloudflared.CloudflaredAsset;
import dev.isksss.ctcm.cloudflared.CloudflaredCommandFactory;
import dev.isksss.ctcm.cloudflared.CloudflaredInstaller;
import dev.isksss.ctcm.cloudflared.CloudflaredManifest;
import dev.isksss.ctcm.cloudflared.CloudflaredManifestLoader;
import dev.isksss.ctcm.cloudflared.ConfigPaths;
import dev.isksss.ctcm.cloudflared.HostValidator;
import dev.isksss.ctcm.cloudflared.HttpCloudflaredDownloader;
import dev.isksss.ctcm.cloudflared.PlatformDetector;
import dev.isksss.ctcm.cloudflared.PlatformKey;
import dev.isksss.ctcm.cloudflared.PortAllocator;
import dev.isksss.ctcm.cloudflared.ProcessHandleRef;
import dev.isksss.ctcm.cloudflared.ProcessReadyWaiter;
import dev.isksss.ctcm.cloudflared.RuntimeProcessLauncher;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class CloudflareTunnelSession {
    private static final Object LOCK = new Object();
    private static final List<ProcessHandleRef> ACTIVE_PROCESSES = new ArrayList<>();

    private CloudflareTunnelSession() {
    }

    public static PreparedTunnel prepare(MinecraftClient client, ServerInfo originalServerInfo) {
        String host = HostValidator.validateCloudflareHost(originalServerInfo.address);
        int localPort = PortAllocator.allocateLocalPort();
        Path executable = ensureCloudflared(client);
        ProcessHandleRef process = startTunnel(executable, host, localPort);
        synchronized (LOCK) {
            ACTIVE_PROCESSES.add(process);
        }
        new ProcessReadyWaiter().waitUntilLocalPortReady(process, localPort, Duration.ofSeconds(15));
        ServerInfo localServerInfo = new ServerInfo(originalServerInfo.name, "localhost:" + localPort, originalServerInfo.isLocal());
        localServerInfo.setResourcePackPolicy(originalServerInfo.getResourcePackPolicy());
        localServerInfo.setFavicon(originalServerInfo.getFavicon());
        ((CloudflareServerInfo) localServerInfo).ctcm$setConnectionType(ConnectionType.DIRECT);
        return new PreparedTunnel(new ServerAddress("localhost", localPort), localServerInfo);
    }

    public static void terminateAll() {
        List<ProcessHandleRef> processes;
        synchronized (LOCK) {
            processes = List.copyOf(ACTIVE_PROCESSES);
            ACTIVE_PROCESSES.clear();
        }
        for (ProcessHandleRef process : processes) {
            process.terminate();
        }
    }

    private static Path ensureCloudflared(MinecraftClient client) {
        CloudflaredManifest manifest = new CloudflaredManifestLoader().loadDefault();
        PlatformKey platform = PlatformDetector.detectCurrent();
        CloudflaredAsset asset = manifest.assetFor(platform);
        ConfigPaths paths = new ConfigPaths(client.runDirectory.toPath());
        Path installDirectory = paths.binDirectory(manifest.version(), platform);
        Path executable = installDirectory.resolve(asset.executablePath());
        if (executable.toFile().isFile()) {
            return executable;
        }
        return new CloudflaredInstaller(new HttpCloudflaredDownloader()).install(asset, installDirectory);
    }

    private static ProcessHandleRef startTunnel(Path executable, String host, int localPort) {
        try {
            return new RuntimeProcessLauncher().start(new CloudflaredCommandFactory().accessTcp(executable, host, localPort));
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Failed to start cloudflared", e);
        }
    }

    public record PreparedTunnel(ServerAddress address, ServerInfo serverInfo) {
    }
}
