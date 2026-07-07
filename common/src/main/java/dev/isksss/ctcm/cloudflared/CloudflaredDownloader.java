package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;

public interface CloudflaredDownloader {
    void download(URI source, Path destination) throws IOException;
}
