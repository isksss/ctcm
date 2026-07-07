package dev.isksss.ctcm.cloudflared;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CloudflaredManifestLoader {
    private static final String DEFAULT_RESOURCE = "/dev/isksss/ctcm/cloudflared/cloudflared-manifest.json";

    private final Gson gson = new Gson();

    public CloudflaredManifest loadDefault() {
        InputStream input = CloudflaredManifestLoader.class.getResourceAsStream(DEFAULT_RESOURCE);
        if (input == null) {
            throw new CtcmException(ErrorCategory.MANIFEST_ERROR, "Missing cloudflared manifest resource");
        }
        try (input) {
            return load(input);
        } catch (IOException e) {
            throw new CtcmException(ErrorCategory.MANIFEST_ERROR, "Failed to close cloudflared manifest", e);
        }
    }

    public CloudflaredManifest load(InputStream input) {
        Objects.requireNonNull(input, "input");
        JsonObject root = gson.fromJson(new InputStreamReader(input, StandardCharsets.UTF_8), JsonObject.class);
        String version = requiredString(root, "version");
        JsonArray assetArray = root.getAsJsonArray("assets");
        if (assetArray == null || assetArray.isEmpty()) {
            throw new CtcmException(ErrorCategory.MANIFEST_ERROR, "cloudflared manifest has no assets");
        }
        List<CloudflaredAsset> assets = new ArrayList<>();
        for (JsonElement element : assetArray) {
            JsonObject asset = element.getAsJsonObject();
            assets.add(new CloudflaredAsset(
                    PlatformKey.parse(requiredString(asset, "platform")),
                    URI.create(requiredString(asset, "downloadUrl")),
                    requiredString(asset, "sha256"),
                    ArchiveType.valueOf(requiredString(asset, "archiveType")),
                    requiredString(asset, "executablePath")
            ));
        }
        return new CloudflaredManifest(version, assets);
    }

    private static String requiredString(JsonObject object, String name) {
        if (object == null || !object.has(name) || object.get(name).isJsonNull()) {
            throw new CtcmException(ErrorCategory.MANIFEST_ERROR, "Missing manifest field: " + name);
        }
        return object.get(name).getAsString();
    }
}
