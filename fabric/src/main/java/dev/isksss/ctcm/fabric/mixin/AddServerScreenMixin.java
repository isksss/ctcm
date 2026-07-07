package dev.isksss.ctcm.fabric.mixin;

import dev.isksss.ctcm.fabric.CloudflareServerInfo;
import dev.isksss.ctcm.fabric.ConnectionType;
import net.minecraft.client.gui.screen.AddServerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AddServerScreen.class)
public abstract class AddServerScreenMixin extends Screen {
    @Shadow
    @Final
    private ServerInfo server;

    protected AddServerScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void ctcm$addConnectionTypeButton(CallbackInfo ci) {
        ConnectionType current = ((CloudflareServerInfo) server).ctcm$getConnectionType();
        addDrawableChild(CyclingButtonWidget.builder(AddServerScreenMixin::connectionTypeText)
                .values(ConnectionType.values())
                .initially(current)
                .build(width / 2 - 100, height / 4 + 96, 200, 20, Text.translatable("ctcm.connection_type"),
                        (button, value) -> ((CloudflareServerInfo) server).ctcm$setConnectionType(value)));
    }

    @ModifyConstant(method = "init", constant = @Constant(intValue = 96))
    private int ctcm$moveAddButtonDown(int value) {
        return value + 24;
    }

    @ModifyConstant(method = "init", constant = @Constant(intValue = 120))
    private int ctcm$moveCancelButtonDown(int value) {
        return value + 24;
    }

    private static Text connectionTypeText(ConnectionType connectionType) {
        return Text.translatable("ctcm.connection_type." + connectionType.serializedName());
    }
}
