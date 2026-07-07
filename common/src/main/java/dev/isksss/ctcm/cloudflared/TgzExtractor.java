package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.zip.GZIPInputStream;

final class TgzExtractor {
    private static final int BLOCK_SIZE = 512;

    private TgzExtractor() {
    }

    static void extractFile(Path archive, String entryName, Path destination) throws IOException {
        Objects.requireNonNull(archive, "archive");
        Objects.requireNonNull(entryName, "entryName");
        Objects.requireNonNull(destination, "destination");
        try (InputStream input = new GZIPInputStream(Files.newInputStream(archive))) {
            byte[] header = new byte[BLOCK_SIZE];
            while (readFully(input, header) == BLOCK_SIZE && !isZeroBlock(header)) {
                String name = readString(header, 0, 100);
                long size = readOctal(header, 124, 12);
                if (name.equals(entryName) || name.endsWith("/" + entryName)) {
                    Files.createDirectories(destination.getParent());
                    try (var output = Files.newOutputStream(destination)) {
                        copyExactly(input, output, size);
                    }
                    skipPadding(input, size);
                    return;
                }
                skip(input, size);
                skipPadding(input, size);
            }
        }
        throw new IOException("Entry not found in tgz: " + entryName);
    }

    private static int readFully(InputStream input, byte[] buffer) throws IOException {
        int offset = 0;
        while (offset < buffer.length) {
            int read = input.read(buffer, offset, buffer.length - offset);
            if (read < 0) {
                return offset;
            }
            offset += read;
        }
        return offset;
    }

    private static boolean isZeroBlock(byte[] block) {
        for (byte value : block) {
            if (value != 0) {
                return false;
            }
        }
        return true;
    }

    private static String readString(byte[] buffer, int offset, int length) {
        int end = offset;
        while (end < offset + length && buffer[end] != 0) {
            end++;
        }
        return new String(Arrays.copyOfRange(buffer, offset, end), StandardCharsets.UTF_8);
    }

    private static long readOctal(byte[] buffer, int offset, int length) {
        String value = readString(buffer, offset, length).trim();
        return value.isEmpty() ? 0 : Long.parseLong(value, 8);
    }

    private static void skipPadding(InputStream input, long size) throws IOException {
        long padding = (BLOCK_SIZE - (size % BLOCK_SIZE)) % BLOCK_SIZE;
        skip(input, padding);
    }

    private static void skip(InputStream input, long bytes) throws IOException {
        long remaining = bytes;
        while (remaining > 0) {
            long skipped = input.skip(remaining);
            if (skipped <= 0) {
                if (input.read() < 0) {
                    throw new IOException("Unexpected end of tgz");
                }
                skipped = 1;
            }
            remaining -= skipped;
        }
    }

    private static void copyExactly(InputStream input, java.io.OutputStream output, long bytes) throws IOException {
        byte[] buffer = new byte[8192];
        long remaining = bytes;
        while (remaining > 0) {
            int read = input.read(buffer, 0, (int) Math.min(buffer.length, remaining));
            if (read < 0) {
                throw new IOException("Unexpected end of tgz");
            }
            output.write(buffer, 0, read);
            remaining -= read;
        }
    }
}
