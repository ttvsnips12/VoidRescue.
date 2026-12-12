package net.mcreator.theringssmpplugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class FortuneBoost implements Listener {
   private static final int LEVEL = 5;
   private static final Random RANDOM = new Random();
   private static final Map<UUID, Long> UNTIL = new HashMap<>();
   private static Plugin plugin;
   private static boolean installed;

   public static void install(Plugin var0) {
      if (!installed) {
         installed = true;
         plugin = var0;
         Bukkit.getPluginManager().registerEvents(new FortuneBoost(), var0);
      }
   }

   public static boolean start(TheringssmppluginMod var0, final Player var1) {
      double var2 = var0.param(TheringssmppluginMod.Ability.DUMB_WAYS, "seconds", 60.0);
      long var4 = Math.max(1000L, Math.round(var2 * 1000.0));
      long var6 = System.currentTimeMillis();
      UUID var8 = var1.getUniqueId();
      final long var9 = var6 + var4;
      UNTIL.put(var8, var9);
      var0.msg(var1, "Fortune V for " + Math.round(var2) + "s: ores and crops you break drop extra!", NamedTextColor.GOLD);
      if (plugin != null) {
         Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
               Long var1x = FortuneBoost.UNTIL.get(var1.getUniqueId());
               if (var1x != null && var1x == var9) {
                  FortuneBoost.UNTIL.remove(var1.getUniqueId());
                  var1.sendMessage("§6Fortune V wore off.");
               }
            }
         }, Math.max(1L, var4 / 50L));
      }

      return true;
   }

   public static boolean active(UUID var0) {
      Long var1 = UNTIL.get(var0);
      if (var1 == null) {
         return false;
      } else if (System.currentTimeMillis() > var1) {
         UNTIL.remove(var0);
         return false;
      } else {
         return true;
      }
   }

   static int oreDrops(int var0) {
      int var1 = RANDOM.nextInt(7) - 1;
      if (var1 < 0) {
         var1 = 0;
      }

      return var0 * (var1 + 1);
   }

   static int uniformBonus(int var0, int var1) {
      return Math.min(var1, var0 + RANDOM.nextInt(6));
   }

   static int cropBonus(int var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < 8; var2++) {
         if (RANDOM.nextDouble() < 0.5714285714285714) {
            var1++;
         }
      }

      return var0 + var1;
   }

   static boolean isOreBlock(String var0) {
      return var0.endsWith("_ORE") || var0.equals("GLOWSTONE") || var0.equals("SEA_LANTERN") || var0.equals("MELON") || var0.equals("NETHER_WART");
   }

   static boolean isCropBlock(String var0) {
      return var0.equals("WHEAT") || var0.equals("CARROTS") || var0.equals("POTATOES") || var0.equals("BEETROOTS");
   }

   static int boosted(String var0, String var1, int var2) {
      if (var2 <= 0) {
         return var2;
      } else {
         int var3 = var2;
         switch (var1) {
            case "COAL":
            case "DIAMOND":
            case "EMERALD":
            case "QUARTZ":
            case "RAW_IRON":
            case "RAW_COPPER":
            case "RAW_GOLD":
               if (isOreBlock(var0)) {
                  var3 = oreDrops(var2);
               }
               break;
            case "LAPIS_LAZULI":
            case "REDSTONE":
               if (isOreBlock(var0)) {
                  var3 = oreDrops(var2);
               }
               break;
            case "GLOWSTONE_DUST":
               if (isOreBlock(var0)) {
                  var3 = uniformBonus(var2, 4);
               }
               break;
            case "PRISMARINE_CRYSTALS":
               if (isOreBlock(var0)) {
                  var3 = uniformBonus(var2, 5);
               }
               break;
            case "MELON_SLICE":
               if (isOreBlock(var0)) {
                  var3 = uniformBonus(var2, 9);
               }
               break;
            case "NETHER_WART":
               if (isOreBlock(var0)) {
                  var3 = uniformBonus(var2, 99);
               }
               break;
            case "WHEAT_SEEDS":
            case "BEETROOT_SEEDS":
            case "CARROT":
            case "POTATO":
               if (isCropBlock(var0)) {
                  var3 = cropBonus(var2);
               }
         }

         return Math.min(64, var3);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onDrops(BlockDropItemEvent var1) {
      try {
         Player var2 = var1.getPlayer();
         if (var2 == null || !active(var2.getUniqueId())) {
            return;
         }

         String var3 = var1.getBlockState().getType().name();

         for (Item var6 : var1.getItems()) {
            ItemStack var7 = var6.getItemStack();
            int var8 = var7.getAmount();
            int var9 = boosted(var3, var7.getType().name(), var8);
            if (var9 != var8) {
               var7.setAmount(var9);
               var6.setItemStack(var7);
            }
         }
      } catch (Throwable var10) {
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent var1) {
      UNTIL.remove(var1.getPlayer().getUniqueId());
   }
}
