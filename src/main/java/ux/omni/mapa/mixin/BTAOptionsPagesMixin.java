package ux.omni.mapa.mixin;

import net.minecraft.client.gui.options.data.OptionsPages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.mapa.client.BTAClient;

@Mixin(value = OptionsPages.class, remap = false)
public class BTAOptionsPagesMixin {

    @Inject(method = "init", at = @At("TAIL"))
    private static void mapa$onInitOptionsPages(CallbackInfo ci) {
        BTAClient.registerOptions();
    }
}
