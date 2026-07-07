package dev.isksss.ctcm.fabric;

import dev.isksss.ctcm.cloudflared.CloudflaredManifestLoader;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CtcmFabricClient implements ClientModInitializer {
    public static final String MOD_ID = "ctcm";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        String cloudflaredVersion = new CloudflaredManifestLoader().loadDefault().version();
        LOGGER.info("Cloudflare Tunnel Client Mod initialized with cloudflared {}", cloudflaredVersion);
    }
}
