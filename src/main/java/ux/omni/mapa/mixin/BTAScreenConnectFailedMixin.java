package ux.omni.mapa.mixin;

import net.minecraft.client.gui.ScreenConnectFailed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.core.MPCore;

@Mixin(value = ScreenConnectFailed.class, remap = false)
public class BTAScreenConnectFailedMixin {

    @Inject(method = "init", at = @At("HEAD"))
    private void mapa$onConnectFailed(CallbackInfo ci) {
        if (!MPCore.isInitialized()) return;

        MPClient client = MPClient.get();
        if (client != null) {
            client.clearServerIdentity();
        }
    }
}
