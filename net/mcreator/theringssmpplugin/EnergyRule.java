package net.mcreator.theringssmpplugin;

import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class EnergyRule {
   private EnergyRule() {
   }

   public static boolean hasEnergy(TheringssmppluginMod var0, boolean var1, PlayerInventory var2, List<ItemStack> var3) {
      try {
         if (var0.getConfig().getBoolean("ringsettings.energy.drop-when-empty", false)) {
            return true;
         } else {
            if (var1) {
               for (ItemStack var7 : var2.getContents()) {
                  if (var7 != null && var0.canLower(var7)) {
                     return true;
                  }
               }
            } else {
               for (ItemStack var10 : var3) {
                  if (var10 != null && var0.canLower(var10)) {
                     return true;
                  }
               }
            }

            return false;
         }
      } catch (Throwable var8) {
         return true;
      }
   }
}
