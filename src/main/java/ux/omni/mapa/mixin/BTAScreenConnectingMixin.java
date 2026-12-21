package ux.omni.mapa.mixin;


import net.minecraft.client.gui.ButtonElement;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.core.MPClientSession;
import ux.omni.mapa.core.MPCore;
import ux.omni.mapa.core.ServerIdentity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenConnecting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ScreenConnecting.class, remap = false)
public class BTAScreenConnectingMixin {

    @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;Ljava/lang/String;I)V", at = @At("HEAD"))
    private static void mapa$captureServerHead(Minecraft minecraft, String hostName, int port, CallbackInfo ci) {
        // Constructor HEAD runs before super() and before changeWorld(null).
        rememberServer(hostName, port);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onInit(Minecraft minecraft, String hostName, int port, CallbackInfo ci) {
        rememberServer(hostName, port);
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"))
    private void mapa$onCancel(ButtonElement button, CallbackInfo ci) {
        if (button == null || button.id != 0) return;
        if (!MPCore.isInitialized()) return;

        MPClient client = MPClient.get();
        if (client != null) {
            client.clearServerIdentity();
        }
    }

    @Unique
    private static void rememberServer(String hostName, int port) {
        if (!MPCore.isInitialized()) return;

        String identity = ServerIdentity.format(hostName, port);
        if (!ServerIdentity.isUsable(identity)) return;

        MPClientSession session = MPCore.getClientSession();
        if (session != null) {
            session.setServerName(identity);
        }
    }
}
