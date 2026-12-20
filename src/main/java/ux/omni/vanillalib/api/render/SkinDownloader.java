package ux.omni.vanillalib.api.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureDownloaded;
import ux.omni.vanillalib.api.resources.Identifier;
import ux.omni.vanillalib.mixin.accessor.TextureManagerAccessor;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class SkinDownloader {
    private static final String PROFILE_URL = "https://sessionserver.mojang.com/session/minecraft/profile/";

    public static CompletableFuture<PlayerSkin> downloadSkin(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                URL url = new URL(PROFILE_URL + uuid.toString().replace("-", ""));
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                if (connection.getResponseCode() == 200) {
                    JsonObject profile = JsonParser.parseReader(new InputStreamReader(connection.getInputStream())).getAsJsonObject();
                    String textureBase64 = profile.getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();

                    String json = new String(Base64.getDecoder().decode(textureBase64));
                    JsonObject textureJson = JsonParser.parseString(json).getAsJsonObject();
                    JsonObject skinInfo = textureJson.getAsJsonObject("textures").getAsJsonObject("SKIN");

                    String skinUrl = skinInfo.get("url").getAsString();
                    String model = "default";
                    if (skinInfo.has("metadata") && skinInfo.getAsJsonObject("metadata").has("model")) {
                        model = skinInfo.getAsJsonObject("metadata").get("model").getAsString();
                    }

                    String textureKey = "/vanillalib/skins/" + uuid;
                    Identifier skinId = Identifier.of("vanillalib", "skins/" + uuid);

                    Minecraft mc = Minecraft.getMinecraft();
                    // Используем PlayerSkinParser для обрезки 32 -> 64 если нужно (как в BTA)
                    TextureDownloaded texture = new TextureDownloaded(skinUrl, new ImageParserPlayer());

                    TextureManagerAccessor accessor = (TextureManagerAccessor) mc.textureManager;
                    accessor.getTextureMap().put(textureKey, texture);
                    ((ITextureManager) mc.textureManager).vanillalib$getDownloadedTextures().put(textureKey, texture);

                    PlayerSkin.ModelType modelType = model.equals("slim") ? PlayerSkin.ModelType.SLIM : PlayerSkin.ModelType.WIDE;
                    return new PlayerSkin(skinId, modelType);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        });
    }
}
