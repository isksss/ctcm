package dev.isksss.ctcm.fabric.mixin;

import dev.isksss.ctcm.fabric.CloudflareServerInfo;
import dev.isksss.ctcm.fabric.CloudflareTunnelSession;
import dev.isksss.ctcm.fabric.ConnectionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin {
    private static final ThreadLocal<Boolean> CTCM_CONNECTING_LOCALHOST = ThreadLocal.withInitial(() -> false);

    @Inject(
            method = "connect(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/network/ServerAddress;Lnet/minecraft/client/network/ServerInfo;Z)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void ctcm$connectThroughCloudflare(
            Screen parent,
            MinecraftClient client,
            ServerAddress address,
            ServerInfo serverInfo,
            boolean quickPlay,
            CallbackInfo ci
    ) {
        if (Boolean.TRUE.equals(CTCM_CONNECTING_LOCALHOST.get()) || !(serverInfo instanceof CloudflareServerInfo cloudflareServerInfo)) {
            return;
        }
        if (cloudflareServerInfo.ctcm$getConnectionType() != ConnectionType.CLOUDFLARE) {
            return;
        }
        ci.cancel();
        try {
            CloudflareTunnelSession.PreparedTunnel tunnel = CloudflareTunnelSession.prepare(client, serverInfo);
            CTCM_CONNECTING_LOCALHOST.set(true);
            try {
                ConnectScreen.connect(parent, client, tunnel.address(), tunnel.serverInfo(), quickPlay);
            } finally {
                CTCM_CONNECTING_LOCALHOST.set(false);
            }
        } catch (RuntimeException e) {
            CloudflareTunnelSession.terminateAll();
            client.setScreen(new DisconnectedScreen(
                    parent,
                    Text.translatable("ctcm.error.connect_failed"),
                    Text.literal(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()),
                    ScreenTexts.BACK
            ));
        }
    }
}
