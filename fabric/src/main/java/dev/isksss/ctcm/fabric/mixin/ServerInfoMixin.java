package dev.isksss.ctcm.fabric.mixin;

import dev.isksss.ctcm.fabric.CloudflareServerInfo;
import dev.isksss.ctcm.fabric.ConnectionType;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerInfo.class)
public abstract class ServerInfoMixin implements CloudflareServerInfo {
    @Unique
    private static final String CTCM_CONNECTION_TYPE_KEY = "ctcm:connectionType";

    @Unique
    private ConnectionType ctcm$connectionType = ConnectionType.DIRECT;

    @Override
    public ConnectionType ctcm$getConnectionType() {
        return ctcm$connectionType;
    }

    @Override
    public void ctcm$setConnectionType(ConnectionType connectionType) {
        ctcm$connectionType = connectionType == null ? ConnectionType.DIRECT : connectionType;
    }

    @Inject(method = "toNbt", at = @At("RETURN"))
    private void ctcm$writeConnectionType(CallbackInfoReturnable<NbtCompound> cir) {
        ConnectionType connectionType = ctcm$getConnectionType();
        if (connectionType != ConnectionType.DIRECT) {
            cir.getReturnValue().putString(CTCM_CONNECTION_TYPE_KEY, connectionType.serializedName());
        }
    }

    @Inject(method = "fromNbt", at = @At("RETURN"))
    private static void ctcm$readConnectionType(NbtCompound root, CallbackInfoReturnable<ServerInfo> cir) {
        ServerInfo serverInfo = cir.getReturnValue();
        if (serverInfo instanceof CloudflareServerInfo cloudflareServerInfo) {
            cloudflareServerInfo.ctcm$setConnectionType(ConnectionType.fromSerializedName(root.getString(CTCM_CONNECTION_TYPE_KEY)));
        }
    }
}
