package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

public final class HttpCloudflaredDownloader implements CloudflaredDownloader {
    private final HttpClient client;

    public HttpCloudflaredDownloader() {
        this(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build());
    }

    public HttpCloudflaredDownloader(HttpClient client) {
        this.client = Objects.requireNonNull(client, "client");
    }

    @Override
    public void download(URI source, Path destination) throws IOException {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(destination, "destination");
        Files.createDirectories(destination.getParent());
        HttpRequest request = HttpRequest.newBuilder(source)
                .timeout(Duration.ofMinutes(5))
                .GET()
                .build();
        try {
            HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(destination));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                Files.deleteIfExists(destination);
                throw new IOException("Unexpected HTTP status: " + response.statusCode());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while downloading cloudflared", e);
        }
    }
}
