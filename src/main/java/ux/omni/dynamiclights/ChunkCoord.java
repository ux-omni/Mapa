package ux.omni.dynamiclights;

import java.util.Objects;

public class ChunkCoord {
   public final int x;
   public final int z;

   public ChunkCoord(int x, int z) {
      this.x = x;
      this.z = z;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         ChunkCoord that = (ChunkCoord)o;
         return this.x == that.x && this.z == that.z;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.x, this.z);
   }
}
