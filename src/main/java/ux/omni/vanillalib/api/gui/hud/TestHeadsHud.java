package ux.omni.vanillalib.api.gui.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.PlayerProfile;
import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.gui.components.PlayerFaceExtractor;
import ux.omni.vanillalib.api.entity.SkinAPI;
import ux.omni.vanillalib.api.render.PlayerSkin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TestHeadsHud {

    public static void render(GuiGraphics graphics, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentWorld == null || mc.thePlayer == null) return;

        // ТЕСТ: Рисуем красный квадрат, чтобы проверить, работает ли рендер вообще
        graphics.fill(0, 0, 50, 50, 0xFFFF0000);

        int size = 16;
        int spacing = 2;
        int x = 50; // Сдвинем чуть-чуть, чтобы не перекрывать тест

        List<UUID> uuids = new ArrayList<>();
        if (mc.isMultiplayerWorld() && mc.thePlayer instanceof PlayerLocalMultiplayer player) {
            PacketHandlerClient netHandler = player.sendQueue;
            if (netHandler != null && netHandler.players != null) {
                for (PlayerProfile profile : netHandler.players) {
                    if (profile.uuid != null) {
                        uuids.add(profile.uuid);
                    }
                }
            }
        }

        if (uuids.isEmpty()) {
            uuids.add(mc.thePlayer.uuid);
        }

        int screenHeight = mc.resolution.getScaledHeightScreenCoords();
        int totalHeight = uuids.size() * (size + spacing) - spacing;
        int startY = (screenHeight - totalHeight) / 2;

        for (int i = 0; i < uuids.size(); i++) {
            int currentY = startY + i * (size + spacing);
            drawPlayerHead(graphics, uuids.get(i), x, currentY, size);
        }
    }

    private static void drawPlayerHead(GuiGraphics graphics, UUID uuid, int x, int y, int size) {
        PlayerSkin skin = SkinAPI.getSkin(uuid);
        if (skin != null && skin.texture() != null) {
            PlayerFaceExtractor.drawFace(graphics, skin.texture(), x, y, size, true);
        }
    }
}
