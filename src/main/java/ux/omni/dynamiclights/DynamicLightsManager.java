package ux.omni.dynamiclights;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.shader.Shader;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.IItemHolding;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.ItemStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL41;

public class DynamicLightsManager {
   private static final Map<Integer, DynamicLightSource> lightSources = new ConcurrentHashMap<>();
   private static final Minecraft mc = Minecraft.getMinecraft();
   private static final int SCAN_RADIUS = 32;
   private static int tickCounter = 0;
   private static final FloatBuffer posBuffer = BufferUtils.createFloatBuffer(48);
   private static final FloatBuffer levelBuffer = BufferUtils.createFloatBuffer(16);

   public static void update() {
      if (mc.currentWorld != null && mc.thePlayer != null) {
         tickCounter++;

         for (DynamicLightSource source : lightSources.values()) {
            int currentLevel = getEntityLightLevel(source.entity);
            if (!source.isRemoved() && source.entity.world == mc.currentWorld && currentLevel > 0) {
               source.lightLevel = currentLevel;
               source.updatePos();
               if (source.getDistanceSqFromLastUpdate() > 0.01 || source.lightLevel != source.lastUpdateLightLevel) {
                  markBlocksForUpdate(source);
                  source.syncUpdatePos();
               }
            } else {
               lightSources.remove(source.entity.id);
               markBlocksForUpdate(source);
            }
         }

         if (tickCounter % 10 == 0) {
            for (Entity entity : mc.currentWorld.getLoadedEntityList()) {
               if (!lightSources.containsKey(entity.id)) {
                  double dx = entity.x - mc.thePlayer.x;
                  double dy = entity.y - mc.thePlayer.y;
                  double dz = entity.z - mc.thePlayer.z;
                  if (!(dx * dx + dy * dy + dz * dz > 1024.0)) {
                     int level = getEntityLightLevel(entity);
                     if (level > 0) {
                        DynamicLightSource newSource = new DynamicLightSource(entity, level);
                        lightSources.put(entity.id, newSource);
                        markBlocksForUpdate(newSource);
                     }
                  }
               }
            }
         }
      } else {
         lightSources.clear();
      }
   }

   private static void markBlocksForUpdate(DynamicLightSource source) {
      if (mc.renderGlobal == null) return;
      int radius = source.lightLevel;
      int lastRadius = source.lastUpdateLightLevel;

      int minX = (int) Math.floor(Math.min(source.x, source.lastUpdateX) - Math.max(radius, lastRadius));
      int minY = (int) Math.floor(Math.min(source.y, source.lastUpdateY) - Math.max(radius, lastRadius));
      int minZ = (int) Math.floor(Math.min(source.z, source.lastUpdateZ) - Math.max(radius, lastRadius));
      int maxX = (int) Math.ceil(Math.max(source.x, source.lastUpdateX) + Math.max(radius, lastRadius));
      int maxY = (int) Math.ceil(Math.max(source.y, source.lastUpdateY) + Math.max(radius, lastRadius));
      int maxZ = (int) Math.ceil(Math.max(source.z, source.lastUpdateZ) + Math.max(radius, lastRadius));

      mc.renderGlobal.setBlocksDirty(minX, minY, minZ, maxX, maxY, maxZ);
   }


   public static int getLightAt(int x, int y, int z) {
      int maxLight = 0;

      for (DynamicLightSource source : lightSources.values()) {
         double dx = x + 0.5 - source.x;
         double dy = y + 0.5 - source.y;
         double dz = z + 0.5 - source.z;
         double distSq = dx * dx + dy * dy + dz * dz;
         double radiusSq = source.lightLevel * source.lightLevel;
         if (distSq < radiusSq) {
            double dist = Math.sqrt(distSq);
            int light = (int)(source.lightLevel * (1.0 - dist / source.lightLevel));
            if (light > maxLight) {
               maxLight = light;
            }
         }
      }

      return maxLight;
   }

   public static void bindUniforms(Shader shader) {
      if (shader != null && shader.isEnabled() && mc.activeCamera != null) {
         List<DynamicLightSource> sources = new ArrayList<>(lightSources.values());
         int count = Math.min(sources.size(), 16);
         float pt = mc.timer.partialTicks;
         posBuffer.clear();
         levelBuffer.clear();

         for (int i = 0; i < count; i++) {
            DynamicLightSource s = sources.get(i);
            double x = s.entity.xo + (s.entity.x - s.entity.xo) * pt;
            double y = s.entity.yo + (s.entity.y - s.entity.yo) * pt + s.entity.bbHeight / 2.0;
            double z = s.entity.zo + (s.entity.z - s.entity.zo) * pt;
            posBuffer.put((float)x).put((float)y).put((float)z);
            levelBuffer.put(s.lightLevel);
         }

         posBuffer.flip();
         levelBuffer.flip();
         int posLoc = shader.getUniform("u_DynamicLightPositions");
         int levelLoc = shader.getUniform("u_DynamicLightLevels");
         int countLoc = shader.getUniform("u_DynamicLightCount");
         if (countLoc >= 0) {
            GL41.glUniform1i(countLoc, count);
         }

         if (posLoc >= 0) {
            GL41.glUniform3fv(posLoc, posBuffer);
         }

         if (levelLoc >= 0) {
            GL41.glUniform1fv(levelLoc, levelBuffer);
         }
      }
   }

   private static int getEntityLightLevel(Entity entity) {
      int maxLight = 0;
      if (entity instanceof Player p) {
         maxLight = Math.max(maxLight, LightConfig.getLightLevel(p.inventory.getCurrentItem()));
         ItemStack helmet = p.getItemInArmorSlot(HumanArmorShape.HEAD);
         if (helmet != null) {
            maxLight = Math.max(maxLight, LightConfig.getLightLevel(helmet));
         }
      } else if (entity instanceof IItemHolding) {
         maxLight = Math.max(maxLight, LightConfig.getLightLevel(((IItemHolding)entity).getHeldItem()));
      }

      if (entity instanceof EntityItem) {
         maxLight = Math.max(maxLight, LightConfig.getLightLevel(((EntityItem)entity).item));
      }

      if (entity.remainingFireTicks > 0) {
         maxLight = Math.max(maxLight, 15);
      }

      return maxLight;
   }
}
