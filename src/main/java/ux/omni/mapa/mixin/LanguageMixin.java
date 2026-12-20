package ux.omni.mapa.mixin;

import net.minecraft.core.lang.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Mixin(value = Language.class, remap = false)
public abstract class LanguageMixin {

    @Shadow
    protected Properties entries;

    @Shadow
    public abstract String getId();

    @Inject(method = "<init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/zip/ZipFile;)V", at = @At("RETURN"))
    private void injectTranslationsZip(String id, String name, String region, java.util.List credits, java.util.zip.ZipFile zipFile, CallbackInfo ci) {
        loadModTranslations(id);
    }

    @Inject(method = "<init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/io/File;)V", at = @At("RETURN"))
    private void injectTranslationsFile(String id, String name, String region, java.util.List credits, java.io.File directory, CallbackInfo ci) {
        loadModTranslations(id);
    }

    private void loadModTranslations(String langId) {
        String[] paths = {
            "/assets/mapa/lang/" + langId + "/" + langId + ".lang",
            "/assets/mapa/lang/" + langId + ".lang",
            "/lang/mapa/" + langId + ".lang"
        };
        for (String path : paths) {
            try (InputStream stream = Language.class.getResourceAsStream(path)) {
                if (stream != null) {
                    Properties props = new Properties();
                    props.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
                    this.entries.putAll(props);
                    break;
                }
            } catch (Exception ignored) {
            }
        }
    }
}
