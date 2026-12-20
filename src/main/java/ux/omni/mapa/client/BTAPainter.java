package ux.omni.mapa.client;

import ux.omni.mapa.client.platform.NAPainter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.Texture;

public class BTAPainter extends NAPainter {

    @Override
    public void drawString(String text, int x, int y, int color, boolean shadow) {
        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        if (shadow) {
            mc.font.render(text, x, y).setShadow().setColor(color).call();
        } else {
            mc.font.render(text, x, y).setColor(color).call();
        }
    }

    @Override
    public int getStringWidth(String str) {
        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        return mc.font.stringWidth(str);
    }

    @Override
    public void drawString(String text, int x, int y, int color) {
        drawString(text, x, y, color, false);
    }

    @Override
    public int getMinecraftTextureId(String string) {
        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        Texture texture = mc.textureManager.loadTextureNoDefault(string);
        if (texture == null) return -1;
        return texture.id();
    }

    @Override
    public void drawCenteredString(String text, int centerX, int y, int color) {
        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        mc.font.render(text, centerX - getStringWidth(text) / 2, y).setShadow().setColor(color).call();
    }

}
