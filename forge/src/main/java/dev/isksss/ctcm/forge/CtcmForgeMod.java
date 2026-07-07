package dev.isksss.ctcm.forge;

import dev.isksss.ctcm.cloudflared.CloudflaredManifestLoader;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CtcmForgeMod.MOD_ID)
public final class CtcmForgeMod {
    public static final String MOD_ID = "ctcm";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public CtcmForgeMod() {
        String cloudflaredVersion = new CloudflaredManifestLoader().loadDefault().version();
        LOGGER.info("Cloudflare Tunnel Client Mod initialized with cloudflared {}", cloudflaredVersion);
    }
}
