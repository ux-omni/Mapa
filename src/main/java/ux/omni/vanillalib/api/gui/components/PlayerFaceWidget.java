package ux.omni.vanillalib.api.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.resources.Identifier;
import ux.omni.vanillalib.api.entity.SkinAPI;

import java.util.UUID;

public class PlayerFaceWidget extends AbstractWidget {
    private final UUID playerUuid;

    public PlayerFaceWidget(int x, int y, int size, UUID playerUuid) {
        super(x, y, size, size, Component.empty());
        this.playerUuid = playerUuid;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Identifier texture = SkinAPI.getSkin(playerUuid).texture();
        PlayerFaceExtractor.drawFace(graphics, texture, x, y, width, true);
    }
}
