package ux.omni.dynamiclights;

import net.minecraft.core.entity.Entity;

public class DynamicLightSource {
   public final Entity entity;
   public int lightLevel;
   public double x;
   public double y;
   public double z;
   public double lastUpdateX;
   public double lastUpdateY;
   public double lastUpdateZ;
   public int lastUpdateLightLevel;
   public boolean pendingRemoval = false;

   public DynamicLightSource(Entity entity, int lightLevel) {
      this.entity = entity;
      this.lightLevel = lightLevel;
      this.updatePos();
      this.syncUpdatePos();
   }

   public void updatePos() {
      this.x = this.entity.x;
      this.y = this.entity.y + this.entity.bbHeight / 2.0;
      this.z = this.entity.z;
   }

   public void syncUpdatePos() {
      this.lastUpdateX = this.x;
      this.lastUpdateY = this.y;
      this.lastUpdateZ = this.z;
      this.lastUpdateLightLevel = this.lightLevel;
   }

   public boolean isRemoved() {
      return this.entity.isRemoved();
   }

   public double getDistanceSqFromLastUpdate() {
      double dx = this.x - this.lastUpdateX;
      double dy = this.y - this.lastUpdateY;
      double dz = this.z - this.lastUpdateZ;
      return dx * dx + dy * dy + dz * dz;
   }
}
