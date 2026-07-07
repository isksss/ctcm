package dev.isksss.ctcm.fabric.mixin;

import dev.isksss.ctcm.fabric.CloudflareTunnelSession;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "disconnect()V", at = @At("HEAD"))
    private void ctcm$terminateTunnelsOnDisconnect(CallbackInfo ci) {
        CloudflareTunnelSession.terminateAll();
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void ctcm$terminateTunnelsOnStop(CallbackInfo ci) {
        CloudflareTunnelSession.terminateAll();
    }
}
