package net.mcreator.theringssmpplugin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public final class IceAgeFx {
   private static final Random RANDOM = new Random();
   private static volatile double scale = 0.55;
   private static Player viewer;
   private static List<LivingEntity> snapshot;

   private IceAgeFx() {
   }

   public static void setScale(double var0) {
      scale = Math.max(0.0, Math.min(2.0, var0));
   }

   public static void setViewer(Player var0) {
      viewer = var0;
   }

   public static void emit(World var0, Particle var1, Location var2, int var3, double var4, double var6, double var8, double var10, double var12) {
      try {
         double var14 = scale * var12;
         if (var14 <= 0.0 || var0 == null) {
            return;
         }

         Player var16 = viewer;
         int var17;
         if (var3 <= 0) {
            if (var14 < 1.0 && RANDOM.nextDouble() > var14) {
               return;
            }

            var17 = 0;
         } else {
            var17 = Math.max(1, (int)Math.round(var3 * Math.min(1.0, var14)));
         }

         if (var16 != null) {
            var16.spawnParticle(var1, var2, var17, var4, var6, var8, var10);
         } else {
            var0.spawnParticle(var1, var2, var17, var4, var6, var8, var10);
         }
      } catch (Throwable var18) {
      }
   }

   public static void prepare(World var0, List<Location> var1) {
      snapshot = null;

      try {
         if (var0 == null || var1 == null || var1.isEmpty()) {
            return;
         }

         double var2 = Double.MAX_VALUE;
         double var4 = Double.MAX_VALUE;
         double var6 = Double.MAX_VALUE;
         double var8 = -Double.MAX_VALUE;
         double var10 = -Double.MAX_VALUE;
         double var12 = -Double.MAX_VALUE;

         for (Location var15 : var1) {
            var2 = Math.min(var2, var15.getX());
            var8 = Math.max(var8, var15.getX());
            var4 = Math.min(var4, var15.getY());
            var10 = Math.max(var10, var15.getY());
            var6 = Math.min(var6, var15.getZ());
            var12 = Math.max(var12, var15.getZ());
         }

         double var23 = (var8 - var2) / 2.0 + 3.0;
         double var16 = (var10 - var4) / 2.0 + 5.0;
         double var18 = (var12 - var6) / 2.0 + 3.0;
         Location var20 = new Location(var0, (var2 + var8) / 2.0, (var4 + var10) / 2.0, (var6 + var12) / 2.0);
         Collection var21 = var0.getNearbyLivingEntities(var20, var23, var16, var18);
         snapshot = new ArrayList<>(var21);
      } catch (Throwable var22) {
         snapshot = null;
      }
   }

   public static Collection<LivingEntity> near(World var0, Location var1, double var2, double var4, double var6) {
      List var8 = snapshot;
      if (var8 == null) {
         return var0.getNearbyLivingEntities(var1, var2, var4, var6);
      } else {
         ArrayList var9 = new ArrayList();
         double var10 = var1.getX();
         double var12 = var1.getY();
         double var14 = var1.getZ();

         for (LivingEntity var17 : (Iterable<LivingEntity>)(Iterable<?>)(var8)) {
            Location var18 = var17.getLocation();
            if (Math.abs(var18.getX() - var10) <= var2 + 1.5
               && Math.abs(var18.getZ() - var14) <= var6 + 1.5
               && var18.getY() >= var12 - var4 - 1.0
               && var18.getY() <= var12 + var4 + 2.0) {
               var9.add(var17);
            }
         }

         return var9;
      }
   }

   public static void release() {
      snapshot = null;
   }
}
