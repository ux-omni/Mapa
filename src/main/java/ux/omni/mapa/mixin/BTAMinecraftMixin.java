package ux.omni.mapa.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.world.WorldClient;
import net.minecraft.core.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.ui.screens.map.MapScreen;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoint;
import ux.omni.mapa.client.ui.screens.waypoint.WaypointCreateScreen;
import ux.omni.mapa.client.ui.screens.waypoint.WaypointListScreen;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoints;
import ux.omni.mapa.core.MPCore;
import ux.omni.mapa.core.ServerIdentity;

import static ux.omni.mapa.client.BTAClient.*;

@Mixin(value = Minecraft.class, remap = false)
public class BTAMinecraftMixin {

    @Shadow
    @Nullable
    public Screen currentScreen;

    @Shadow
    public PlayerLocal thePlayer;

    @Shadow
    @Nullable
    private String serverName;

    @Shadow
    private int serverPort;

    @Unique boolean mapa$deathTriggered = false;

    @Inject(method = "changeWorld(Lnet/minecraft/client/world/WorldClient;Ljava/lang/String;Lnet/minecraft/core/entity/player/Player;)V", at = @At("HEAD"))
    private void mapa$onChangeWorldHead(WorldClient newWorld, String message, Player player, CallbackInfo ci) {
        if (!MPCore.isInitialized()) return;
        MPClient client = MPClient.get();
        if (client == null) return;

        boolean leavingActiveWorld = client.isInWorld() && newWorld == null;
        client.onWorldLeft();
        if (leavingActiveWorld) {
            client.clearServerIdentity();
        }
    }

    @Inject(method = "changeWorld(Lnet/minecraft/client/world/WorldClient;Ljava/lang/String;Lnet/minecraft/core/entity/player/Player;)V", at = @At("TAIL"))
    private void mapa$onChangeWorldTail(WorldClient newWorld, String message, Player player, CallbackInfo ci) {
        if (!MPCore.isInitialized()) return;
        MPClient client = MPClient.get();
        if (client == null) return;

        if (newWorld != null) {
            if (newWorld.isClientSide) {
                restoreMultiplayerIdentity(client);
            } else {
                client.clearServerIdentity();
            }
            client.tick();
        }
    }

    @Inject(method = "setServer(Ljava/lang/String;I)V", at = @At("TAIL"))
    private void mapa$onSetServer(String name, int port, CallbackInfo ci) {
        if (!MPCore.isInitialized()) return;
        MPClient client = MPClient.get();
        if (client == null) return;

        String identity = ServerIdentity.format(name, port);
        if (ServerIdentity.isUsable(identity)) {
            client.setServerName(identity);
        }
    }

    @Inject(method = "runTick", at = @At("TAIL"))
    private void mapa$onTick(CallbackInfo ci) {
        if (!MPCore.isInitialized()) return;

        MPClient client = MPClient.get();
        Minecraft mc = (Minecraft) (Object) this;
        if (client != null && mc.currentWorld != null && mc.isMultiplayerWorld()) {
            restoreMultiplayerIdentity(client);
        }

        MPCore.tick();

        if (this.thePlayer == null) return;
        if (thePlayer.getHealth() > 0) mapa$deathTriggered = false;
        if (this.thePlayer.getHealth() <= 0 && !mapa$deathTriggered) {
            mapa$deathTriggered = true;

            if (ux.omni.mapa.client.ui.screens.settings.Settings.deathWaypointEnabled) {
                String wpName = net.minecraft.core.lang.I18n.getInstance().translateKey("mapa.waypoint.death");
                if (wpName == null || wpName.equals("mapa.waypoint.death")) wpName = "Death point";

                Waypoint deathWp = new Waypoint(
                        wpName,
                        (int) this.thePlayer.x,
                        (int) this.thePlayer.y,
                        (int) this.thePlayer.z,
                        0xFFCC2222);
                deathWp.iconIndex = 83;

                Waypoints.add(deathWp);
            }
        }
    }

    @Inject(method = "checkBoundInputs", at = @At("HEAD"))
    private void mapa$checkBoundInputs(InputDevice device, CallbackInfoReturnable<Boolean> cir) {
        if (this.currentScreen != null) return;
        if (!MPCore.isInitialized()) return;

        MPClient client = MPClient.get();
        if (client == null || client.getPlatform() == null) return;

        if (KEY_MAP.isPressEvent(device)) {
            client.getPlatform().screen.openNacScreen(new MapScreen(null));
        } else if (KEY_WAYPOINTS.isPressEvent(device)) {
            client.getPlatform().screen.openNacScreen(new WaypointListScreen(null));
        } else if (KEY_ADD_WAYPOINT.isPressEvent(device)) {
            client.getPlatform().screen.openNacScreen(new WaypointCreateScreen(null));
        } else if (KEY_MINIMAP_ENLARGE.isPressEvent(device)) {
            if (client.getMinimapRenderer() != null) {
                client.getMinimapRenderer().toggleEnlarge();
            }
        }
    }

    @Unique
    private void restoreMultiplayerIdentity(MPClient client) {
        String identity = client.getPendingServerName();
        if (!ServerIdentity.isUsable(identity) && this.serverName != null && !this.serverName.isEmpty()) {
            identity = ServerIdentity.format(this.serverName, this.serverPort);
        }
        if (ServerIdentity.isUsable(identity)) {
            client.setServerName(identity);
        }
    }
}
