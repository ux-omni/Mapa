package ux.omni.vanillalib.mixin.accessor;

import net.minecraft.client.render.font.FontRendererDefault;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = FontRendererDefault.class, remap = false)
public interface FontRendererAccessor {
    // В BTA ширины часто хранятся в поле charWidth (или похожем)
    // Я проверю точное имя поля.
}
