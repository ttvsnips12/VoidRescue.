package net.mcreator.theringssmpplugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class SurfTune {
   private static final String[] KEYS = new String[]{
      "steer-speed",
      "steer-ease",
      "height-ease",
      "follow",
      "max-rise",
      "board-smooth",
      "board-lead",
      "ramp-speed",
      "jump-delay",
      "turn-rate",
      "turn-ease",
      "wave-taper",
      "wave-bow",
      "wave-slope",
      "foam"
   };
   private static final double[] SMOOTH = new double[]{0.35, 0.2, 0.2, 0.9, 0.6, 2.0, 2.0, 0.25, 4.0, 5.0, 0.25, 0.55, 0.1, 0.5, 1.0};
   private static final double[] CLASSIC = new double[]{0.3, 1.0, 1.0, 1.0, 1.0, 0.0, 2.0, 0.3, 4.0, 0.0, 0.25, 0.0, 0.0, 0.0, 0.0};
   private static final double[] MIN = new double[]{0.0, 0.01, 0.01, 0.1, 0.1, 0.0, 0.0, 0.05, 0.0, 0.0, 0.05, 0.0, 0.0, 0.0, 0.0};
   private static final double[] MAX = new double[]{1.0, 1.0, 1.0, 1.5, 2.0, 20.0, 6.0, 1.0, 40.0, 12.0, 1.0, 1.0, 0.3, 1.5, 2.0};
   private static final boolean[] WHOLE = new boolean[]{false, false, false, false, false, true, false, false, true, false, false, false, false, false, false};
   private static final String[] INFO = new String[]{
      "top sideways speed in blocks per tick at full steering",
      "how fast sideways speed builds and fades (1 = instant)",
      "how fast the board follows wave height changes (1 = snap)",
      "how firmly you are held to the board spot",
      "top vertical speed in blocks per tick",
      "ticks of smoothing on the board model (0 = off)",
      "ticks ahead the board model is placed",
      "how fast you slide to the front when a ride starts",
      "ticks before jump hops you off the wave",
      "degrees per tick the wave can turn to follow where you look (0 = wave goes straight)",
      "how quickly the wave swings toward your look direction",
      "how much the wave tapers toward its edges (0 = flat wall)",
      "how much the wave front bows into a crescent",
      "how long the sloping back of the wave is (0 = none)",
      "foam and spray along the crest (0 = off)"
   };
   private static final int STEER_SPEED = 0;
   private static final int STEER_EASE = 1;
   private static final int HEIGHT_EASE = 2;
   private static final int FOLLOW = 3;
   private static final int MAX_RISE = 4;
   private static final int BOARD_SMOOTH = 5;
   private static final int BOARD_LEAD = 6;
   private static final int RAMP_SPEED = 7;
   private static final int JUMP_DELAY = 8;
   private static final int TURN_RATE = 9;
   private static final int TURN_EASE = 10;
   private static final int TAPER = 11;
   private static final int BOW = 12;
   private static final int SLOPE = 13;
   private static final int FOAM = 14;
   private static final double[] cur = (double[])SMOOTH.clone();
   private static final int MAX_H = 16;
   private static final List<int[]>[] PROFILES = new List[17];
   private static double profileSlope = -1.0;

   private SurfTune() {
   }

   private static double clamp(int var0, double var1) {
      if (Double.isNaN(var1)) {
         return SMOOTH[var0];
      } else {
         double var3 = Math.max(MIN[var0], Math.min(MAX[var0], var1));
         return WHOLE[var0] ? Math.rint(var3) : var3;
      }
   }

   private static String fmt(double var0) {
      if (var0 == Math.rint(var0)) {
         return Long.toString((long)var0);
      } else {
         String var2 = String.format(Locale.ROOT, "%.3f", var0);

         while (var2.endsWith("0")) {
            var2 = var2.substring(0, var2.length() - 1);
         }

         return var2;
      }
   }

   public static void refresh(FileConfiguration var0) {
      try {
         for (int var1 = 0; var1 < KEYS.length; var1++) {
            cur[var1] = clamp(var1, var0.getDouble("surf." + KEYS[var1], SMOOTH[var1]));
         }
      } catch (Throwable var2) {
         System.arraycopy(SMOOTH, 0, cur, 0, cur.length);
      }
   }

   public static double lateralStep(TheringssmppluginMod.SurfRide var0, double var1) {
      double var3 = var1 * cur[0];
      var0.latVel = var0.latVel + (var3 - var0.latVel) * cur[1];
      return var0.latVel;
   }

   public static double smoothY(TheringssmppluginMod.SurfRide var0, double var1, double var3) {
      if (!var0.ySet) {
         var0.ySet = true;
         var0.ySmooth = var3;
      }

      var0.ySmooth = var0.ySmooth + (var1 - var0.ySmooth) * cur[2];
      return var0.ySmooth;
   }

   public static double follow(double var0) {
      return var0 * cur[3];
   }

   public static double vy(double var0) {
      double var2 = cur[4];
      double var4 = var0 * 0.6;
      return var4 > var2 ? var2 : (var4 < -var2 ? -var2 : var4);
   }

   public static int boardTicks() {
      return (int)cur[5];
   }

   public static double boardLead() {
      return cur[6];
   }

   public static double rampSpeed() {
      return cur[7];
   }

   public static int jumpDelay() {
      return (int)cur[8];
   }

   private static double wrap(double var0) {
      while (var0 > Math.PI) {
         var0 -= Math.PI * 2;
      }

      while (var0 < -Math.PI) {
         var0 += Math.PI * 2;
      }

      return var0;
   }

   public static void steerWave(Player var0, Vector var1, Vector var2, TheringssmppluginMod.SurfRide var3, boolean[] var4) {
      try {
         if (var3 == null || !var3.active || cur[9] <= 0.0) {
            return;
         }

         if (var4 != null && var4.length > 0 && var4[0]) {
            return;
         }

         double var5 = Math.atan2(var1.getX(), var1.getZ());
         if (!var3.yawSet) {
            var3.yawSet = true;
            var3.yaw0 = var5;
         }

         Vector var7 = var0.getEyeLocation().getDirection();
         double var8 = var7.getX();
         double var10 = var7.getZ();
         if (Math.hypot(var8, var10) < 0.25) {
            return;
         }

         double var12 = wrap(Math.atan2(var8, var10) - var5);
         double var14 = Math.toRadians(cur[9]);
         double var16 = var12 * cur[10];
         if (var16 > var14) {
            var16 = var14;
         }

         if (var16 < -var14) {
            var16 = -var14;
         }

         var5 += var16;
         var1.setX(Math.sin(var5));
         var1.setZ(Math.cos(var5));
         var2.setX(var1.getZ());
         var2.setZ(-var1.getX());
      } catch (Throwable var18) {
      }
   }

   public static double reach(double var0, double var2, TheringssmppluginMod.SurfRide var4) {
      double var5 = Math.hypot(var0, var2);
      if (var4 == null) {
         return var5;
      } else {
         if (!var4.pathSet) {
            var4.pathSet = true;
            var4.lastDx = var0;
            var4.lastDz = var2;
         }

         var4.path = var4.path + Math.hypot(var0 - var4.lastDx, var2 - var4.lastDz);
         var4.lastDx = var0;
         var4.lastDz = var2;
         return Math.max(var5, var4.path);
      }
   }

   public static float boardYaw(TheringssmppluginMod.SurfRide var0, Vector var1) {
      if (var0 != null && var0.yawSet) {
         double var2 = Math.atan2(var1.getX(), var1.getZ());
         return (float)(-Math.toDegrees(wrap(var2 - var0.yaw0)));
      } else {
         return 0.0F;
      }
   }

   public static double columnScale(double var0, int var2, double var3, int var5) {
      double var6 = Math.abs(var0);
      double var8 = 1.0 - 0.15 * var6 / var5;
      double var10 = Math.cos((Math.PI / 2) * var6 / (var5 + 1.0));
      double var12 = 0.4 + 0.6 * var10 * var10;
      double var14 = var8 + (var12 - var8) * cur[11];
      return var3 * var14 * (1.0 + 0.1 * Math.sin(var2 * 0.45 + var0 * 0.8));
   }

   public static Vector bow(Vector var0, int var1) {
      double var2 = -cur[12] * var1 * var1;
      return new Vector(var0.getX() * var2, 0.0, var0.getZ() * var2);
   }

   public static List<int[]> column(int var0) {
      double var1 = cur[13];
      if (var1 != profileSlope) {
         for (int var3 = 0; var3 < PROFILES.length; var3++) {
            PROFILES[var3] = null;
         }

         profileSlope = var1;
      }

      int var13 = Math.max(0, Math.min(16, var0));
      List var4 = PROFILES[var13];
      if (var4 != null && var13 == var0) {
         return var4;
      } else {
         ArrayList var5 = new ArrayList();

         for (int var6 = 0; var6 < var0; var6++) {
            double var7 = (var6 + 0.5) / var0;
            double var9 = Math.pow(Math.abs(2.0 * var7 - 1.0), 1.6);
            int var11 = (int)Math.round(4.0 * (var7 > 0.5 ? 1.25 : 1.0) * var9);

            for (int var12 = -1; var12 <= var11; var12++) {
               var5.add(new int[]{var12, var6, var12 == var11 && var11 > 0 ? 3 : 1});
            }
         }

         if (var1 <= 0.0) {
            var5.add(new int[]{-2, 0, 3});
            var5.add(new int[]{-3, 0, 7});
         } else {
            for (int var14 = 0; var14 < var0; var14++) {
               int var16 = (int)Math.round((var0 - 1 - var14) * var1);

               for (int var8 = 1; var8 <= var16; var8++) {
                  var5.add(new int[]{-1 - var8, var14, var8 == var16 ? 4 : 1});
               }
            }

            int var15 = (int)Math.round((var0 - 1) * var1);
            var5.add(new int[]{-2 - var15, 0, 6});
         }

         if (var13 == var0) {
            PROFILES[var13] = var5;
         }

         return var5;
      }
   }

   public static void fillGaps(Map<Block, Integer> var0, Vector var1) {
      try {
         if (var0 == null || var0.isEmpty()) {
            return;
         }

         if (Math.min(Math.abs(var1.getX()), Math.abs(var1.getZ())) < 0.12) {
            return;
         }

         HashMap var2 = new HashMap();

         for (Entry var4 : var0.entrySet()) {
            Block var5 = (Block)var4.getKey();
            World var6 = var5.getWorld();
            int var7 = var5.getX();
            int var8 = var5.getY();
            int var9 = var5.getZ();

            for (byte var10 = -1; var10 <= 1; var10 += 2) {
               Block var11 = var6.getBlockAt(var7 + 1, var8, var9 + var10);
               if (var0.containsKey(var11)) {
                  Block var12 = var6.getBlockAt(var7 + 1, var8, var9);
                  Block var13 = var6.getBlockAt(var7, var8, var9 + var10);
                  if (!var0.containsKey(var12) && !var0.containsKey(var13)) {
                     var2.put(var12, (Integer)var4.getValue());
                  }
               }
            }
         }

         var0.putAll(var2);
      } catch (Throwable var14) {
      }
   }

   private static int n(double var0) {
      int var2 = (int)Math.round(var0);
      return var2 < 1 ? 1 : var2;
   }

   public static void foam(World var0, Location var1, Vector var2, Vector var3, int var4, double var5, double var7) {
      try {
         double var9 = cur[14] * var7;
         if (var9 <= 0.0 || var0 == null) {
            return;
         }

         DustOptions var11 = new DustOptions(Color.fromRGB(240, 250, 255), 1.3F);

         for (int var12 = -5; var12 <= 5; var12++) {
            double var13 = columnScale(var12, var4, var5, 5);
            int var15 = Math.max(1, (int)Math.round(8.0 * var13));
            double var16 = -cur[12] * var12 * var12;
            double var18 = var3.getX() * var12 + var2.getX() * var16;
            double var20 = var3.getZ() * var12 + var2.getZ() * var16;
            Location var22 = var1.clone().add(var18, var15 + 0.3, var20);
            Location var23 = var22.clone().add(var2.getX() * 3.2, -0.5, var2.getZ() * 3.2);
            var0.spawnParticle(Particle.SPLASH, var23, n(3.0 * var9), 0.4, 0.2, 0.4, 0.0);
            var0.spawnParticle(Particle.DUST, var23, n(2.0 * var9), 0.35, 0.15, 0.35, 0.0, var11);
            if ((var12 & 1) == 0) {
               var0.spawnParticle(Particle.CLOUD, var22, n(var9), 0.3, 0.15, 0.3, 0.02);
            }

            if (var4 % 4 == 0 && (var12 + 6) % 3 == 0) {
               Location var24 = var1.clone().add(var18 + var2.getX() * 4.0, 0.4, var20 + var2.getZ() * 4.0);
               var0.spawnParticle(Particle.CLOUD, var24, n(2.0 * var9), 0.6, 0.1, 0.6, 0.01);
            }
         }
      } catch (Throwable var25) {
      }
   }

   public static boolean handles(String[] var0) {
      return var0 != null && var0.length > 0 && var0[0] != null && var0[0].equalsIgnoreCase("tune");
   }

   private static int indexOf(String var0) {
      for (int var1 = 0; var1 < KEYS.length; var1++) {
         if (KEYS[var1].equalsIgnoreCase(var0)) {
            return var1;
         }
      }

      return -1;
   }

   private static void list(CommandSender var0) {
      var0.sendMessage("§3Tsunami surf tuning §7(/tsunamisurftoggle tune <name> <value>)");

      for (int var1 = 0; var1 < KEYS.length; var1++) {
         var0.sendMessage(
            "§b"
               + KEYS[var1]
               + " §f"
               + fmt(cur[var1])
               + " §8["
               + fmt(MIN[var1])
               + "-"
               + fmt(MAX[var1])
               + ", default "
               + fmt(SMOOTH[var1])
               + "] §7"
               + INFO[var1]
         );
      }

      var0.sendMessage("§7Presets: §f/tsunamisurftoggle tune preset smooth§7 or §fclassic§7. Reset: §ftune reset");
   }

   private static void writeAll(FileConfiguration var0, double[] var1) {
      for (int var2 = 0; var2 < KEYS.length; var2++) {
         var0.set("surf." + KEYS[var2], clamp(var2, var1[var2]));
      }

      refresh(var0);
   }

   public static boolean command(FileConfiguration var0, CommandSender var1, String[] var2) {
      try {
         if (!var1.isOp() && !var1.hasPermission("theringssmpplugin.mod")) {
            var1.sendMessage("§cOnly staff can tune surfing.");
            return false;
         } else {
            refresh(var0);
            if (var2.length == 1) {
               list(var1);
               return false;
            } else {
               String var12 = var2[1];
               if (var12.equalsIgnoreCase("reset")) {
                  writeAll(var0, SMOOTH);
                  var1.sendMessage("§aSurf tuning reset to the smooth defaults.");
                  return true;
               } else if (var12.equalsIgnoreCase("preset")) {
                  String var13 = var2.length > 2 ? var2[2] : "";
                  if (var13.equalsIgnoreCase("smooth")) {
                     writeAll(var0, SMOOTH);
                     var1.sendMessage("§aSurf preset: smooth.");
                     return true;
                  } else if (var13.equalsIgnoreCase("classic")) {
                     writeAll(var0, CLASSIC);
                     var1.sendMessage("§aSurf preset: classic (the original snappy feel).");
                     return true;
                  } else {
                     var1.sendMessage("§cUse: /tsunamisurftoggle tune preset smooth|classic");
                     return false;
                  }
               } else {
                  int var4 = indexOf(var12);
                  if (var4 < 0) {
                     var1.sendMessage("§cUnknown setting '" + var12 + "'.");
                     list(var1);
                     return false;
                  } else if (var2.length < 3) {
                     var1.sendMessage("§b" + KEYS[var4] + " §f" + fmt(cur[var4]) + " §7(" + INFO[var4] + ")");
                     return false;
                  } else {
                     double var5;
                     if (var2[2].equalsIgnoreCase("reset")) {
                        var5 = SMOOTH[var4];
                     } else {
                        try {
                           var5 = Double.parseDouble(var2[2]);
                        } catch (NumberFormatException var10) {
                           var1.sendMessage("§c'" + var2[2] + "' is not a number.");
                           return false;
                        }
                     }

                     double var7 = clamp(var4, var5);
                     var0.set("surf." + KEYS[var4], var7);
                     refresh(var0);
                     var1.sendMessage(
                        "§a" + KEYS[var4] + " set to " + fmt(var7) + (var7 != var5 ? " §7(limited to " + fmt(MIN[var4]) + "-" + fmt(MAX[var4]) + ")" : "")
                     );
                     return true;
                  }
               }
            }
         }
      } catch (Throwable var11) {
         Throwable var3 = var11;

         try {
            var1.sendMessage("§cSurf tuning failed: " + var3);
         } catch (Throwable var9) {
         }

         return false;
      }
   }
}
