package dev.isksss.ctcm.neoforge;

import dev.isksss.ctcm.cloudflared.CloudflaredManifestLoader;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CtcmNeoForgeMod.MOD_ID)
public final class CtcmNeoForgeMod {
    public static final String MOD_ID = "ctcm";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public CtcmNeoForgeMod() {
        String cloudflaredVersion = new CloudflaredManifestLoader().loadDefault().version();
        LOGGER.info("Cloudflare Tunnel Client Mod initialized with cloudflared {}", cloudflaredVersion);
    }
}
