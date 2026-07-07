package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class CloudflaredInstaller {
    private final CloudflaredDownloader downloader;

    public CloudflaredInstaller(CloudflaredDownloader downloader) {
        this.downloader = Objects.requireNonNull(downloader, "downloader");
    }

    public Path install(CloudflaredAsset asset, Path installDirectory) {
        Objects.requireNonNull(asset, "asset");
        Objects.requireNonNull(installDirectory, "installDirectory");

        Path archive = installDirectory.resolve("download-" + asset.platform().key());
        Path executable = installDirectory.resolve(asset.executablePath());
        try {
            Files.createDirectories(installDirectory);
            downloader.download(asset.downloadUrl(), archive);
            String actualDigest = Sha256.digestHex(archive);
            if (!actualDigest.equalsIgnoreCase(asset.sha256())) {
                Files.deleteIfExists(archive);
                throw new CtcmException(ErrorCategory.SHA256_MISMATCH, "cloudflared SHA-256 mismatch");
            }
            extract(asset, archive, installDirectory);
            if (asset.platform().os() != PlatformOs.WINDOWS) {
                makeExecutable(executable);
            }
            Files.deleteIfExists(archive);
            return executable;
        } catch (CtcmException e) {
            throw e;
        } catch (IOException e) {
            throw new CtcmException(ErrorCategory.DOWNLOAD_FAILED, "Failed to install cloudflared", e);
        }
    }

    private static void extract(CloudflaredAsset asset, Path archive, Path installDirectory) throws IOException {
        if (asset.archiveType() == ArchiveType.RAW) {
            Files.copy(archive, installDirectory.resolve(asset.executablePath()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return;
        }
        TgzExtractor.extractFile(archive, asset.executablePath(), installDirectory.resolve(asset.executablePath()));
    }

    private static void makeExecutable(Path executable) throws IOException {
        try {
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(executable);
            permissions = EnumSet.copyOf(permissions);
            permissions.add(PosixFilePermission.OWNER_EXECUTE);
            permissions.add(PosixFilePermission.GROUP_EXECUTE);
            permissions.add(PosixFilePermission.OTHERS_EXECUTE);
            Files.setPosixFilePermissions(executable, permissions);
        } catch (UnsupportedOperationException ignored) {
            executable.toFile().setExecutable(true, false);
        }
    }
}
