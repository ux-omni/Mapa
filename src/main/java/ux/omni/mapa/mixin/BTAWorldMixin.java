package ux.omni.mapa.mixin;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.mapa.client.MapUpdater;
import ux.omni.mapa.core.MPCore;

@Mixin(value = World.class, remap = false)
public abstract class BTAWorldMixin {

    @Inject(method = "markBlockNeedsUpdate(Lnet/minecraft/core/world/pos/TilePosc;)V", at = @At("HEAD"))
    private void mapa$onBlockNeedsUpdate(TilePosc pos, CallbackInfo ci) {
        if (!MPCore.isInitialized() || pos == null) return;
        MapUpdater.get().queuePriorityChunk(pos.x() >> 4, pos.z() >> 4);
    }

    @Inject(method = "markBlocksDirty(Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/world/pos/TilePosc;)V", at = @At("HEAD"))
    private void mapa$onBlocksDirty(TilePosc min, TilePosc max, CallbackInfo ci) {
        if (!MPCore.isInitialized() || min == null || max == null) return;
        int minCX = Math.min(min.x(), max.x()) >> 4;
        int maxCX = Math.max(min.x(), max.x()) >> 4;
        int minCZ = Math.min(min.z(), max.z()) >> 4;
        int maxCZ = Math.max(min.z(), max.z()) >> 4;

        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                MapUpdater.get().queuePriorityChunk(cx, cz);
            }
        }
    }
}
