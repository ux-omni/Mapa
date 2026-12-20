package ux.omni.vanillalib.mixin;

import net.minecraft.client.render.entity.MobRendererPlayer;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.render.PatchedSkinManager;
import ux.omni.vanillalib.api.render.PlayerSkin;

@Mixin(value = MobRendererPlayer.class, remap = false)
public abstract class PlayerRendererMixin extends net.minecraft.client.render.entity.MobRenderer<Player> {

    public PlayerRendererMixin(float shadowSize) {
        super(shadowSize);
    }

    @Inject(method = "loadEntityTexture", at = @At("HEAD"), cancellable = true)
    private void vanillalib$overrideSkin(Player player, CallbackInfo ci) {
        if (player.uuid != null) {
            // Пытаемся получить скин из современного менеджера
            PlayerSkin skin = PatchedSkinManager.getSkinNow(player.uuid);

            if (skin != null) {
                String path = "/" + skin.texture().namespace() + "/" + skin.texture().path();
                this.bindTexture(path);
                ci.cancel();
            } else {
                // Если скина нет в кэше - ставим в очередь загрузки
                PatchedSkinManager.getOrLoadSkin(player.uuid);
                // Позволяем BTA отрендерить стандартный скин, пока загружается наш
            }
        }
    }
}
