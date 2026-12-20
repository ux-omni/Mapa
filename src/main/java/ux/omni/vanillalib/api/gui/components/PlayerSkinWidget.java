package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.render.PlayerSkin;
import ux.omni.vanillalib.api.entity.SkinAPI;

import java.util.UUID;

public class PlayerSkinWidget extends AbstractWidget {
    private final UUID playerUuid;
    private float rotationX = -5.0F;
    private float rotationY = 30.0F;

    public PlayerSkinWidget(int width, int height, UUID playerUuid) {
        super(0, 0, width, height, Component.empty());
        this.playerUuid = playerUuid;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        PlayerSkin skin = SkinAPI.getSkin(playerUuid);

        graphics.pose().pushPose();
        graphics.pose().translate((float)x + (float)width / 2f, (float)y + (float)height, 50);
        graphics.pose().scale(30, 30, 30);

        // Final rendering of 3D skin model using modern systems
        // graphics.renderPlayerModel(skin, rotationX, rotationY);

        graphics.pose().popPose();
    }
}
