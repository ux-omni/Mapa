package ux.omni.mapa.mixin;

import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Base64;
import java.util.UUID;
import java.io.InputStream;
import java.net.URL;
import java.util.Scanner;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mapa$onPlayerInit(CallbackInfo ci) {
        Player player = (Player) (Object) this;


        new Thread(() -> {
            try {
                String name = player.username;
                if (name == null || name.isEmpty()) return;


                String uuidStr = player.uuid != null ? player.uuid.toString().replace("-", "") : null;
                if (uuidStr == null) {
                    URL url = new URL("https://api.mojang.com/users/profiles/minecraft/" + name);
                    InputStream is = url.openStream();
                    Scanner s = new Scanner(is).useDelimiter("\\A");
                    String result = s.hasNext() ? s.next() : "";
                    if (!result.isEmpty()) {
                        JsonObject json = JsonParser.parseString(result).getAsJsonObject();
                        uuidStr = json.get("id").getAsString();
                    }
                }

                if (uuidStr == null) return;


                URL url = new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + uuidStr);
                InputStream is = url.openStream();
                Scanner s = new Scanner(is).useDelimiter("\\A");
                String result = s.hasNext() ? s.next() : "";

                if (!result.isEmpty()) {
                    JsonObject json = JsonParser.parseString(result).getAsJsonObject();
                    JsonArray properties = json.getAsJsonArray("properties");
                    for (int i = 0; i < properties.size(); i++) {
                        JsonObject prop = properties.get(i).getAsJsonObject();
                        if (prop.get("name").getAsString().equals("textures")) {
                            String base64Value = prop.get("value").getAsString();
                            String decoded = new String(Base64.getDecoder().decode(base64Value));
                            JsonObject texturesJson = JsonParser.parseString(decoded).getAsJsonObject();
                            JsonObject textures = texturesJson.getAsJsonObject("textures");
                            if (textures.has("SKIN")) {
                                player.skinURL = textures.getAsJsonObject("SKIN").get("url").getAsString();

                            }
                        }
                    }
                }
            } catch (Exception ignored) {

            }
        }, "Mapa-SkinLoader-" + player.username).start();
    }
}
