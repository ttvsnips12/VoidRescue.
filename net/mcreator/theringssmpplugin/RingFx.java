package net.mcreator.theringssmpplugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public final class RingFx {
   private static final Map<String, Method> METHODS = new HashMap<>();
   private static final Map<UUID, Long> LAST_IMPACT = new HashMap<>();
   private static final Map<String, RingFx.Theme> THEMES = new HashMap<>();
   private static Field ringF;
   private static Field dustF;
   private static Field displayF;
   private static final Set<String> HAS_FLOURISH = Set.of(
      "QUICK_HANDS",
      "TIME_STASIS",
      "PROTEIN_SHAKE",
      "BONE_CRUSHER",
      "HEAVY_LIFT",
      "WILT",
      "CURSE",
      "MINI_VOLCANO",
      "GUST",
      "WIND_DASH",
      "WHIRLPOOL",
      "BUBBLE_SHIELD",
      "NATURES_TOUCH",
      "RING_OF_LIFE",
      "THE_WORLD"
   );
   private static final Set<String> CAST_FX = Set.of(
      "ENTANGLE",
      "VINE_PULL",
      "EARTHQUAKE",
      "FROST_PRISON",
      "ICE_WALK",
      "ICE_AGE",
      "TIME_PRISON",
      "TSUNAMI",
      "FIRE_SHOT",
      "METEOR_FALL",
      "TORNADO",
      "FLASH_STEP",
      "IM_FASTER",
      "EXP_THROW",
      "DUMB_WAYS",
      "GAMBLING_RUSH"
   );
   private static final Set<String> SHOOTS = Set.of("VINE_PULL", "FIRE_SHOT", "EXP_THROW");

   private RingFx() {
   }

   private static Method find(Object var0, String var1, Class<?>... var2) throws Exception {
      String var3 = var1 + "/" + var2.length + "/" + (var2.length > 1 ? var2[1].getSimpleName() : "");
      Method var4 = METHODS.get(var3);
      if (var4 == null) {
         var4 = var0.getClass().getDeclaredMethod(var1, var2);
         var4.setAccessible(true);
         METHODS.put(var3, var4);
      }

      return var4;
   }

   private static void dust(Object var0, Location var1, Color var2, Color var3, float var4) throws Exception {
      find(var0, "fxDust", Location.class, Color.class, Color.class, float.class).invoke(var0, var1, var2, var3, var4);
   }

   private static void particle(Object var0, Particle var1, Location var2, int var3, double var4, double var6, double var8, double var10) throws Exception {
      find(var0, "emitParticle", World.class, Particle.class, Location.class, int.class, double.class, double.class, double.class, double.class)
         .invoke(var0, var2.getWorld(), var1, var2, var3, var4, var6, var8, var10);
   }

   private static void helix(Object var0, Location var1, double var2, double var4, int var6, Color var7, Color var8, int var9) throws Exception {
      find(var0, "fxHelix", Location.class, double.class, double.class, int.class, Color.class, Color.class, int.class)
         .invoke(var0, var1, var2, var4, var6, var7, var8, var9);
   }

   private static void streak(Object var0, Location var1, Location var2, Color var3, Color var4) throws Exception {
      find(var0, "fxStreak", Location.class, Location.class, Color.class, Color.class).invoke(var0, var1, var2, var3, var4);
   }

   private static void ring(Object var0, Location var1, double var2, Color var4) throws Exception {
      find(var0, "shockRing", Location.class, double.class, Color.class).invoke(var0, var1, var2, var4);
   }

   private static Color lighten(Color var0, double var1) {
      int var3 = var0.asRGB();
      int var4 = var3 >> 16 & 0xFF;
      int var5 = var3 >> 8 & 0xFF;
      int var6 = var3 & 0xFF;
      return Color.fromRGB((int)(var4 + (255 - var4) * var1), (int)(var5 + (255 - var5) * var1), (int)(var6 + (255 - var6) * var1));
   }

   private static RingFx.Theme theme(Enum<?> var0) throws Exception {
      String var1 = var0 == null ? "?" : var0.name();
      RingFx.Theme var2 = THEMES.get(var1);
      if (var2 != null) {
         return var2;
      } else {
         Color var3 = Color.fromRGB(235, 235, 235);
         String var4 = "";
         if (var0 != null) {
            if (ringF == null) {
               ringF = var0.getClass().getDeclaredField("ring");
               ringF.setAccessible(true);
            }

            Enum var5 = (Enum)ringF.get(var0);
            var4 = var5.name();
            if (dustF == null) {
               dustF = var5.getClass().getDeclaredField("dust");
               dustF.setAccessible(true);
            }

            var3 = (Color)dustF.get(var5);
         }

         Color var9 = lighten(var3, 0.55);

         var2 = switch (var4) {
            case "CRYO" -> new RingFx.Theme(
               var3, var9, Particle.SNOWFLAKE, Particle.CLOUD, Sound.ENTITY_PLAYER_HURT_FREEZE, Sound.BLOCK_AMETHYST_BLOCK_RESONATE
            );
            case "HARMONY" -> new RingFx.Theme(var3, var9, Particle.HAPPY_VILLAGER, Particle.HEART, Sound.BLOCK_MOSS_BREAK, Sound.BLOCK_BEACON_POWER_SELECT);
            case "HEX" -> new RingFx.Theme(var3, var9, Particle.SOUL, Particle.SQUID_INK, Sound.PARTICLE_SOUL_ESCAPE, Sound.ENTITY_EVOKER_CAST_SPELL);
            case "TIDE" -> new RingFx.Theme(var3, var9, Particle.SPLASH, Particle.BUBBLE_POP, Sound.ENTITY_GENERIC_SPLASH, Sound.ENTITY_PLAYER_SPLASH);
            case "TIME" -> new RingFx.Theme(var3, var9, Particle.ENCHANT, Particle.END_ROD, Sound.BLOCK_AMETHYST_BLOCK_CHIME, Sound.BLOCK_BELL_RESONATE);
            case "VOLCANIC" -> new RingFx.Theme(var3, var9, Particle.FLAME, Particle.LAVA, Sound.BLOCK_LAVA_POP, Sound.ITEM_FIRECHARGE_USE);
            case "CYCLONE" -> new RingFx.Theme(var3, var9, Particle.CLOUD, Particle.POOF, Sound.ENTITY_BREEZE_WIND_BURST, Sound.ENTITY_BREEZE_WHIRL);
            case "FORTUNE" -> new RingFx.Theme(
               var3, var9, Particle.TOTEM_OF_UNDYING, Particle.NOTE, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, Sound.BLOCK_NOTE_BLOCK_BELL
            );
            case "SURGE" -> new RingFx.Theme(
               var3, var9, Particle.ELECTRIC_SPARK, Particle.END_ROD, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, Sound.BLOCK_BEACON_ACTIVATE
            );
            case "TITAN" -> new RingFx.Theme(
               var3, var9, Particle.CRIT, Particle.DAMAGE_INDICATOR, Sound.ENTITY_PLAYER_ATTACK_CRIT, Sound.ENTITY_IRON_GOLEM_ATTACK
            );
            case "VERDANT" -> new RingFx.Theme(var3, var9, Particle.HAPPY_VILLAGER, Particle.SWEEP_ATTACK, Sound.BLOCK_GRASS_BREAK, Sound.ITEM_BONE_MEAL_USE);
            case "SHADOW" -> new RingFx.Theme(var3, var9, Particle.SQUID_INK, Particle.REVERSE_PORTAL, Sound.ENTITY_PLAYER_ATTACK_CRIT, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR);
            case "VENOM" -> new RingFx.Theme(var3, var9, Particle.ITEM_SLIME, Particle.SNEEZE, Sound.BLOCK_SLIME_BLOCK_HIT, Sound.ENTITY_LLAMA_SPIT);
            case "BLOOD" -> new RingFx.Theme(var3, var9, Particle.DAMAGE_INDICATOR, Particle.CRIMSON_SPORE, Sound.ENTITY_PLAYER_ATTACK_STRONG, Sound.ENTITY_WARDEN_HEARTBEAT);
            case "CRYSTAL" -> new RingFx.Theme(var3, var9, Particle.END_ROD, Particle.CRIT, Sound.BLOCK_AMETHYST_BLOCK_HIT, Sound.BLOCK_AMETHYST_BLOCK_RESONATE);
            case "SOLAR" -> new RingFx.Theme(var3, var9, Particle.END_ROD, Particle.WAX_ON, Sound.BLOCK_BEACON_POWER_SELECT, Sound.BLOCK_BEACON_ACTIVATE);
            case "PSYCHIC" -> new RingFx.Theme(var3, var9, Particle.REVERSE_PORTAL, Particle.ENCHANT, Sound.ENTITY_ILLUSIONER_CAST_SPELL, Sound.BLOCK_BEACON_POWER_SELECT);
            default -> new RingFx.Theme(var3, var9, Particle.SMOKE, Particle.LARGE_SMOKE, Sound.ENTITY_PLAYER_ATTACK_STRONG, Sound.ENTITY_WARDEN_NEARBY_CLOSE);
         };
         var2 = new RingFx.Theme(var2.a(), var2.b(), var2.accent(), var2.accent2(), var2.hit(), var2.cast(), glassFor(var4));
         THEMES.put(var1, var2);
         return var2;
      }
   }

   public static void impact(Object var0, Entity var1, double var2, Enum<?> var4) {
      try {
         long var5 = System.nanoTime();
         UUID var7 = var1.getUniqueId();
         Long var8 = LAST_IMPACT.get(var7);
         boolean var9 = var8 == null || var5 - var8 > 350000000L;
         LAST_IMPACT.put(var7, var5);
         if (LAST_IMPACT.size() > 512) {
            LAST_IMPACT.clear();
         }

         double var10 = Math.max(0.0, var2) / 2.0;
         RingFx.Theme var12 = theme(var4);
         Location var13 = var1.getLocation();
         double var14 = Math.max(0.6, var1.getHeight());
         Location var16 = var13.clone().add(0.0, var14 * 0.55, 0.0);
         ThreadLocalRandom var17 = ThreadLocalRandom.current();
         int var18 = (int)Math.min(34.0, 6.0 + var10 * 3.5);
         if (!var9) {
            var18 = Math.max(3, var18 / 3);
         }

         float var19 = (float)(1.0 + Math.min(0.8, var10 * 0.08));
         if (lite(var0)) {
            // Lite hit: a few dust specks, a small themed burst, a sound, and a ground shockwave
            // (one display entity pair) for heavy first hits instead of a particle ring.
            int specks = var9 ? (int)Math.min(8.0, 3.0 + var10) : 2;

            for (int i = 0; i < specks; i++) {
               dust(var0, var16.clone().add(var17.nextGaussian() * 0.3, var17.nextGaussian() * 0.35, var17.nextGaussian() * 0.3), var12.a(), var12.b(), var19);
            }

            particle(var0, var12.accent(), var16, Math.min(5, 2 + (int)var10), 0.25, var14 * 0.2, 0.25, 0.05);
            if (var9) {
               float vol = (float)Math.min(0.9, 0.35 + var10 * 0.08);
               float pitch = (float)(1.25 - Math.min(0.5, var10 * 0.05));
               var16.getWorld().playSound(var16, var12.hit(), vol, pitch);
               if (var10 >= 3.0) {
                  LiteFx.shockwave(var13.clone().add(0.0, 0.05, 0.0), var12.glass(), (float)Math.min(2.6, 1.0 + var10 * 0.18), 6);
                  var16.getWorld().playSound(var16, Sound.ENTITY_PLAYER_ATTACK_STRONG, 0.6F, 0.8F);
               }
            }

            return;
         }

         for (int var20 = 0; var20 < var18; var20++) {
            double var21 = var17.nextGaussian();
            double var23 = var17.nextGaussian();
            double var25 = var17.nextGaussian();
            double var27 = Math.sqrt(var21 * var21 + var23 * var23 + var25 * var25);
            if (!(var27 < 1.0E-4)) {
               double var29 = 0.45 + var17.nextDouble() * 0.5;
               dust(var0, var16.clone().add(var21 / var27 * var29, var23 / var27 * var29 * 1.1, var25 / var27 * var29), var12.a(), var12.b(), var19);
            }
         }

         particle(var0, var12.accent(), var16, Math.min(14, 3 + (int)var10 * 2), 0.3, var14 * 0.25, 0.3, 0.06);
         if (var9 && var10 >= 1.5) {
            particle(var0, var12.accent2(), var16, 5, 0.25, 0.3, 0.25, 0.1);
            ring(var0, var13.clone().add(0.0, 0.05, 0.0), Math.min(2.6, 1.0 + var10 * 0.18), var12.a());
         }

         if (var9) {
            float var32 = (float)Math.min(0.9, 0.35 + var10 * 0.08);
            float var33 = (float)(1.25 - Math.min(0.5, var10 * 0.05));
            var16.getWorld().playSound(var16, var12.hit(), var32, var33);
         }
      } catch (Throwable var31) {
      }
   }

   public static void cast(Object var0, Player var1, Enum<?> var2) {
      try {
         if (var2 == null) {
            return;
         }

         String var3 = var2.name();
         if (HAS_FLOURISH.contains(var3) || !CAST_FX.contains(var3)) {
            return;
         }

         if (displayF == null) {
            displayF = var2.getClass().getDeclaredField("displayName");
            displayF.setAccessible(true);
         }

         boolean var4 = String.valueOf(displayF.get(var2)).contains("(Ultimate)");
         RingFx.Theme var5 = theme(var2);
         Location var6 = var1.getLocation();
         if (lite(var0)) {
            // Lite cast: one expanding themed shockwave and a handful of accent particles instead of
            // a particle ring + helix + 40-60 particles. Ultimates also flash their name to the caster.
            LiteFx.shockwave(var6.clone().add(0.0, 0.05, 0.0), var5.glass(), var4 ? 6.0F : 3.0F, var4 ? 10 : 7);
            particle(var0, var5.accent(), var6.clone().add(0.0, 1.0, 0.0), var4 ? 10 : 5, 0.5, 0.7, 0.5, 0.05);
            if (var4) {
               LiteFx.pop(var6.clone().add(0.0, 1.0, 0.0), var5.glass(), 1.6F, 10, var5.a());
               String name = String.valueOf(displayF.get(var2)).replace(" (Ultimate)", "");
               var1.showTitle(
                  net.kyori.adventure.title.Title.title(
                     net.kyori.adventure.text.Component.empty(),
                     net.kyori.adventure.text.Component.text(name, net.kyori.adventure.text.format.TextColor.color(var5.a().asRGB())),
                     net.kyori.adventure.title.Title.Times.times(java.time.Duration.ofMillis(100L), java.time.Duration.ofMillis(900L), java.time.Duration.ofMillis(300L))
                  )
               );
            }

            var6.getWorld().playSound(var6, var5.cast(), var4 ? 1.2F : 0.7F, var4 ? 0.7F : 1.2F);
            return;
         }

         ring(var0, var6.clone().add(0.0, 0.05, 0.0), var4 ? 7.0 : 3.5, var5.a());
         helix(var0, var6, var4 ? 3.4 : 2.2, var4 ? 1.2 : 0.8, var4 ? 20 : 12, var5.a(), var5.b(), var4 ? 3 : 2);
         particle(var0, var5.accent(), var6.clone().add(0.0, 1.0, 0.0), var4 ? 40 : 16, 0.6, 0.9, 0.6, 0.05);
         if (var4) {
            particle(var0, var5.accent2(), var6.clone().add(0.0, 1.0, 0.0), 24, 1.0, 0.6, 1.0, 0.12);
         }

         if (SHOOTS.contains(var3)) {
            Location var7 = var1.getEyeLocation();
            double var8 = Math.toRadians(var7.getYaw());
            double var10 = Math.toRadians(var7.getPitch());
            double var12 = -Math.sin(var8) * Math.cos(var10);
            double var14 = -Math.sin(var10);
            double var16 = Math.cos(var8) * Math.cos(var10);
            Location var18 = var7.clone().add(var12 * 0.8, var14 * 0.8 - 0.25, var16 * 0.8);
            Location var19 = var7.clone().add(var12 * 4.0, var14 * 4.0 - 0.25, var16 * 4.0);
            streak(var0, var18, var19, var5.a(), var5.b());
            particle(var0, var5.accent2(), var18, 10, 0.15, 0.15, 0.15, 0.04);
         }

         var6.getWorld().playSound(var6, var5.cast(), var4 ? 1.2F : 0.7F, var4 ? 0.7F : 1.2F);
      } catch (Throwable var20) {
      }
   }

   private record Theme(Color a, Color b, Particle accent, Particle accent2, Sound hit, Sound cast, Material glass) {
      Theme(Color a, Color b, Particle accent, Particle accent2, Sound hit, Sound cast) {
         this(a, b, accent, accent2, hit, cast, Material.WHITE_STAINED_GLASS);
      }
   }

   private static Material glassFor(String ring) {
      return switch (ring) {
         case "CRYO", "CRYSTAL" -> Material.LIGHT_BLUE_STAINED_GLASS;
         case "HARMONY", "VENOM" -> Material.LIME_STAINED_GLASS;
         case "HEX" -> Material.PURPLE_STAINED_GLASS;
         case "TIDE", "SURGE" -> Material.CYAN_STAINED_GLASS;
         case "TIME", "PSYCHIC" -> Material.MAGENTA_STAINED_GLASS;
         case "VOLCANIC" -> Material.ORANGE_STAINED_GLASS;
         case "FORTUNE", "SOLAR" -> Material.YELLOW_STAINED_GLASS;
         case "TITAN", "BLOOD", "POMNI" -> Material.RED_STAINED_GLASS;
         case "VERDANT" -> Material.GREEN_STAINED_GLASS;
         case "SHADOW" -> Material.BLACK_STAINED_GLASS;
         default -> Material.WHITE_STAINED_GLASS;
      };
   }

   private static boolean lite(Object mod) {
      return !(mod instanceof TheringssmppluginMod m) || m.liteFx;
   }
}
