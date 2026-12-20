package ux.omni.vanillalib.api.gui.font;

import net.minecraft.client.render.font.Fonts;
import net.minecraft.client.render.font.Font;

public class VanillaFontSet extends FontSet {

    public VanillaFontSet() {
        Font btaFont = Fonts.DEFAULT;
        // Нам не нужно регистрировать провайдеры вручную,
        // мы можем переопределить getGlyph для прямой работы с BTA.
    }

    @Override
    public BakedGlyph getGlyph(int codepoint) {
        // Пробуем получить из кэша
        BakedGlyph cached = super.getGlyph(codepoint);
        if (cached != null) return cached;

        // Если нет в кэше, создаем из BTA Fonts
        Font btaFont = Fonts.DEFAULT;
        if (btaFont.canRenderChar((char)codepoint)) {
            float width = (float) btaFont.charWidthDouble((char)codepoint);
            // СоздаемBakedSheetGlyph с правильными UV из BTA
            // В BTA текстура 16x16 символов
            int row = codepoint / 16;
            int col = codepoint % 16;
            float u0 = col / 16.0f;
            float v0 = row / 16.0f;
            float u1 = (col + 1) / 16.0f;
            float v1 = (row + 1) / 16.0f;

            return new BakedSheetGlyph(() -> width, u0, u1, v0, v1, 0, width, 0, 8);
        }
        return null;
    }
}
