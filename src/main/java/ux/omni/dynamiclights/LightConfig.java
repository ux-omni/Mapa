package ux.omni.dynamiclights;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;

public class LightConfig {
   private static final Int2IntMap itemLightLevels = new Int2IntOpenHashMap();

   private static void addLight(Item item, int level) {
      if (item != null) {
         itemLightLevels.put(item.id, level);
      }
   }

   private static void addLight(Block block, int level) {
      if (block != null) {
         itemLightLevels.put(block.id(), level);
      }
   }

   public static int getLightLevel(ItemStack stack) {
      return stack != null && stack.getItem() != null ? itemLightLevels.getOrDefault(stack.itemID, 0) : 0;
   }

   public static boolean isLightSource(ItemStack stack) {
      return getLightLevel(stack) > 0;
   }

   static {
      addLight(Blocks.TORCH_COAL, 14);
      addLight(Blocks.TORCH_REDSTONE_ACTIVE, 7);
      addLight(Blocks.GLOWSTONE, 15);
      addLight(Blocks.LAMP_IDLE, 15);
      addLight(Blocks.LAMP_ACTIVE, 15);
      addLight(Blocks.BRAZIER_ACTIVE, 15);
      addLight(Blocks.FIRE, 15);
      addLight(Blocks.FIRE_COLD, 15);
      addLight(Blocks.FIRE_SULFURIC, 15);
      addLight(Blocks.FLUID_LAVA_STILL, 15);
      addLight(Blocks.FLUID_LAVA_FLOWING, 15);
      addLight(Blocks.PUMICE_WET, 10);
      addLight(Blocks.PUMPKIN_CARVED_ACTIVE, 15);
      addLight(Blocks.PUMPKIN_REDSTONE, 15);
      addLight(Blocks.EMBER, 5);
      addLight(Items.TOOL_FIRESTRIKER_IRON, 14);
      addLight(Items.TOOL_FIRESTRIKER_STEEL, 14);
      addLight(Items.DUST_REDSTONE, 7);
      addLight(Items.DUST_GLOWSTONE, 8);
      addLight(Items.LANTERN_FIREFLY_ORANGE, 15);
      addLight(Items.LANTERN_FIREFLY_BLUE, 15);
      addLight(Items.LANTERN_FIREFLY_GREEN, 15);
      addLight(Items.LANTERN_FIREFLY_RED, 15);
   }
}
