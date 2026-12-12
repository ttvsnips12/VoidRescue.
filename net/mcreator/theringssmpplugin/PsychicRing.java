package net.mcreator.theringssmpplugin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class PsychicRing implements Listener {
   static final double MAX_STAMINA = 100.0;
   static final double REGEN_TICK = 0.3;
   static final double GRAB_COST = 5.0;
   static final double THROW_COST = 15.0;
   static final double SPHERE_COST = 20.0;
   static final double DRAIN_TICK = 0.15;
   static final int MAX_HELD = 5;
   static final double GRASP_RANGE = 30.0;
   static final double HOLD_DISTANCE = 7.0;
   static final double GOD_RADIUS = 30.0;
   static final double AWARE_RADIUS = 32.0;
   static final int SPHERE_TICKS = 100;
   static final double SPHERE_RADIUS = 9.0;
   static final double THROW_HP = 14.0;
   static final double THROW_SPLASH_HP = 8.0;
   static final double SPHERE_HP = 20.0;
   static final double JUDGMENT_HP = 36.0;
   static final double JUDGMENT_SPLASH_HP = 20.0;
   static final int JUDGMENT_GATHER = 30;
   static final int JUDGMENT_COMPRESS = 25;
   static final double NORMAL_GRAVITY = 0.08;
   static final Color PSY = Color.fromRGB(200, 90, 255);
   private static final Random RANDOM = new Random();
   static TheringssmppluginMod mod;
   static boolean installed;
   static boolean glowBroken;
   static boolean forceGrab;
   static final Map<UUID, PsychicRing.State> STATES = new HashMap<>();
   static final Map<UUID, UUID> HELD_BY = new HashMap<>();
   static final List<PsychicRing.Flight> FLIGHTS = new ArrayList<>();
   static int ticker;

   public static void install(TheringssmppluginMod var0) {
      if (!installed) {
         installed = true;
         mod = var0;
         Bukkit.getPluginManager().registerEvents(new PsychicRing(), var0);
         Bukkit.getScheduler().runTaskTimer(var0, new Runnable() {
            @Override
            public void run() {
               try {
                  PsychicRing.tick();
               } catch (Throwable var2) {
               }
            }
         }, 20L, 1L);
      }
   }

   static boolean owns(UUID var0) {
      EnumSet var1 = mod.ownedCache.get(var0);
      return var1 != null && var1.contains(TheringssmppluginMod.Ring.PSYCHIC);
   }

   static boolean isHeld(LivingEntity var0) {
      return HELD_BY.containsKey(var0.getUniqueId());
   }

   public static boolean immune(LivingEntity var0) {
      try {
         return !forceGrab && var0 instanceof Player && mod != null && owns(var0.getUniqueId());
      } catch (Throwable var2) {
         return false;
      }
   }

   public static boolean cast(TheringssmppluginMod var0, Player var1, TheringssmppluginMod.Ability var2) {
      try {
         PsychicRing.State var3 = stateOf(var1);
         String var4 = var2.name();
         switch (var4) {
            case "PSYCHIC_GRASP":
               return grasp(var1, var3);
            case "GRAVITATIONAL_ANNIHILATION":
               return annihilation(var1, var3);
            case "GOD_COMPLEX":
               return godComplex(var1, var3);
            default:
               return false;
         }
      } catch (Throwable var7) {
         return false;
      }
   }

   public static boolean preUse(TheringssmppluginMod var0, Player var1, TheringssmppluginMod.Ability var2) {
      try {
         String var3 = var2.name();
         if (var3.equals("GOD_COMPLEX")) {
            PsychicRing.State var4 = STATES.get(var1.getUniqueId());
            if (var4 != null && var4.judgment != null) {
               var0.msg(var1, "Divine Judgment is already falling.", NamedTextColor.GRAY);
               return true;
            } else if (var4 != null && var4.godUntil > System.currentTimeMillis()) {
               startJudgment(var1, var4);
               return true;
            } else {
               return false;
            }
         } else {
            return isMovementAbility(var3) ? movementBlocked(var1) : false;
         }
      } catch (Throwable var5) {
         return false;
      }
   }

   static boolean isMovementAbility(String var0) {
      return var0.equals("WIND_DASH")
         || var0.equals("FLASH_STEP")
         || var0.startsWith("TELEPORT")
         || var0.equals("ICE_WALK")
         || var0.equals("HAUNT")
         || var0.equals("TIME_STASIS");
   }

   public static boolean movementBlocked(Player var0) {
      try {
         long var1 = System.currentTimeMillis();
         Location var3 = var0.getLocation();

         for (Entry var5 : STATES.entrySet()) {
            PsychicRing.State var6 = (PsychicRing.State)var5.getValue();
            if ((var6.godUntil > var1 || var6.judgment != null) && !((UUID)var5.getKey()).equals(var0.getUniqueId())) {
               Player var7 = Bukkit.getPlayer((UUID)var5.getKey());
               if (var7 != null && var7.getWorld() == var0.getWorld() && !(var7.getLocation().distanceSquared(var3) > 900.0) && mod.isEnemy(var7, var0)) {
                  mod.msg(var0, "A psychic ruler holds gravity here: movement abilities are crushed!", NamedTextColor.DARK_PURPLE);
                  return true;
               }
            }
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   static PsychicRing.State stateOf(Player var0) {
      PsychicRing.State var1 = STATES.get(var0.getUniqueId());
      if (var1 == null) {
         var1 = new PsychicRing.State();
         STATES.put(var0.getUniqueId(), var1);
      }

      return var1;
   }

   static boolean godActive(PsychicRing.State var0) {
      return var0.godUntil > System.currentTimeMillis();
   }

   static boolean grasp(Player var0, PsychicRing.State var1) {
      LivingEntity var2 = pick(var0, var1);
      if (var2 != null) {
         return grab(var0, var1, var2, godActive(var1));
      } else if (!var1.held.isEmpty()) {
         return throwAll(var0, var1);
      } else {
         mod.msg(var0, "No enemy in sight to grasp.", NamedTextColor.GRAY);
         return false;
      }
   }

   static LivingEntity pick(Player var0, PsychicRing.State var1) {
      Location var2 = var0.getEyeLocation();
      Vector var3 = var2.getDirection().clone().normalize();
      List var4 = mod.enemiesNear(var0, var2, 30.0);
      if (var4 == null) {
         return null;
      } else {
         LivingEntity var5 = null;
         double var6 = 1.0;
         Iterator var8 = var4.iterator();

         while (true) {
            LivingEntity var9;
            double var13;
            while (true) {
               if (!var8.hasNext()) {
                  return var5;
               }

               var9 = (LivingEntity)var8.next();
               if (var9 != null && !var9.getUniqueId().equals(var0.getUniqueId()) && !isHeld(var9)) {
                  Location var10 = var9.getLocation();
                  double var11 = var9.getHeight();
                  var13 = Math.min(
                     aimScore(var2, var3, var10, var11 * 0.5), Math.min(aimScore(var2, var3, var10, var11 * 0.9), aimScore(var2, var3, var10, var11 * 0.15))
                  );
                  if (var13 < var6) {
                     try {
                        if (!var0.hasLineOfSight(var9)) {
                           continue;
                        }
                     } catch (Throwable var16) {
                     }
                     break;
                  }
               }
            }

            var6 = var13;
            var5 = var9;
         }
      }
   }

   static double aimScore(Location var0, Vector var1, Location var2, double var3) {
      double var5 = var2.getX() - var0.getX();
      double var7 = var2.getY() + var3 - var0.getY();
      double var9 = var2.getZ() - var0.getZ();
      double var11 = Math.sqrt(var5 * var5 + var7 * var7 + var9 * var9);
      if (!(var11 < 0.5) && !(var11 > 30.0)) {
         double var13 = (var5 * var1.getX() + var7 * var1.getY() + var9 * var1.getZ()) / var11;
         if (var13 <= 0.0) {
            return 99.0;
         } else {
            double var15 = var11 * Math.sqrt(Math.max(0.0, 1.0 - var13 * var13));
            double var17 = 1.1 + 0.06 * var11;
            return var15 > var17 ? 99.0 : var15 / var17;
         }
      } else {
         return 99.0;
      }
   }

   static boolean hold(LivingEntity var0) {
      forceGrab = true;

      try {
         mod.freeze(var0, 40, PSY, false);
      } finally {
         forceGrab = false;
      }

      return mod.frozen.containsKey(var0.getUniqueId());
   }

   static boolean grab(Player var0, PsychicRing.State var1, LivingEntity var2, boolean var3) {
      if (var1.held.size() >= 5) {
         mod.msg(var0, "You can only hold 5 enemies at once.", NamedTextColor.GRAY);
         return false;
      } else {
         double var4 = var3 ? 0.0 : 5.0;
         if (var1.stamina < var4) {
            mod.msg(var0, "Not enough Psychic Stamina (" + Math.round(var1.stamina) + "/" + Math.round(var4) + ")", NamedTextColor.RED);
            return false;
         } else if (!hold(var2)) {
            mod.msg(var0, "That target resists your mind.", NamedTextColor.GRAY);
            return false;
         } else {
            var1.stamina -= var4;
            var1.held.add(var2);
            double var6 = var0.getEyeLocation().distance(var2.getLocation().add(0.0, var2.getHeight() * 0.5, 0.0));
            var1.holdDist.put(var2.getUniqueId(), Math.max(3.5, Math.min(12.0, var6)));
            HELD_BY.put(var2.getUniqueId(), var0.getUniqueId());
            World var8 = var2.getWorld();
            Location var9 = var2.getLocation().add(0.0, var2.getHeight() * 0.5, 0.0);
            line(var8, var0.getEyeLocation().add(0.0, -0.4, 0.0), var9, 14, 1.2F);
            mod.emitParticle(var8, Particle.END_ROD, var9, 14, 0.4, 0.5, 0.4, 0.05);
            var8.playSound(var9, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.0F, 1.6F);
            var8.playSound(var9, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 0.8F, 0.6F);
            return true;
         }
      }
   }

   static boolean throwAll(Player var0, PsychicRing.State var1) {
      double var2 = godActive(var1) ? 0.0 : 15.0;
      if (var1.stamina < var2) {
         mod.msg(var0, "Not enough Psychic Stamina to throw (" + Math.round(var1.stamina) + "/" + Math.round(var2) + ")", NamedTextColor.RED);
         return false;
      } else {
         var1.stamina -= var2;
         Vector var4 = var0.getEyeLocation().getDirection().clone().normalize();
         int var5 = 0;

         for (LivingEntity var7 : new ArrayList<>(var1.held)) {
            release(var7);
            Vector var8 = var4.clone().multiply(2.4);
            var8.setY(var8.getY() + 0.12);
            var7.setVelocity(var8);
            FLIGHTS.add(new PsychicRing.Flight(var7, var0, var8.length()));
            var5++;
         }

         var1.held.clear();
         var1.holdDist.clear();
         World var9 = var0.getWorld();
         Location var10 = var0.getEyeLocation();
         var9.playSound(var10, Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 0.6F);
         var9.playSound(var10, Sound.ENTITY_WARDEN_SONIC_CHARGE, 0.7F, 1.4F);
         mod.emitParticle(var9, Particle.END_ROD, var10.clone().add(var4.getX() * 1.5, var4.getY() * 1.5 - 0.3, var4.getZ() * 1.5), 20, 0.3, 0.3, 0.3, 0.2);
         return var5 > 0;
      }
   }

   static void release(LivingEntity var0) {
      try {
         mod.releaseFrozen(var0.getUniqueId());
      } catch (Throwable var2) {
      }

      HELD_BY.remove(var0.getUniqueId());
   }

   static boolean annihilation(Player var0, PsychicRing.State var1) {
      if (var1.sphere != null || var1.judgment != null) {
         mod.msg(var0, "Your gravity field is already active.", NamedTextColor.GRAY);
         return false;
      } else if (var1.stamina < 20.0) {
         mod.msg(var0, "Not enough Psychic Stamina (" + Math.round(var1.stamina) + "/" + Math.round(20.0) + ")", NamedTextColor.RED);
         return false;
      } else {
         Location var2 = var0.getEyeLocation();
         Vector var3 = var2.getDirection().clone().normalize();
         List var4 = mod.enemiesNear(var0, var2, 32.0);
         double var5 = 0.0;

         for (double var7 = 1.0; var7 <= 30.0; var7 += 0.5) {
            double var9 = var2.getX() + var3.getX() * var7;
            double var11 = var2.getY() + var3.getY() * var7;
            double var13 = var2.getZ() + var3.getZ() * var7;
            Block var15 = var0.getWorld().getBlockAt((int)Math.floor(var9), (int)Math.floor(var11), (int)Math.floor(var13));
            if (!var15.isPassable()) {
               break;
            }

            var5 = var7;
            boolean var16 = false;
            if (var4 != null) {
               for (LivingEntity var18 : (Iterable<LivingEntity>)(Iterable<?>)(var4)) {
                  if (var18 != null && !var18.getUniqueId().equals(var0.getUniqueId())) {
                     Location var19 = var18.getLocation();
                     double var20 = var19.getX() - var9;
                     double var22 = var19.getY() + var18.getHeight() * 0.5 - var11;
                     double var24 = var19.getZ() - var13;
                     if (var20 * var20 + var22 * var22 + var24 * var24 <= 6.25) {
                        var16 = true;
                        break;
                     }
                  }
               }
            }

            if (var16) {
               break;
            }
         }

         var5 = Math.max(6.0, var5);
         PsychicRing.Sphere var27 = new PsychicRing.Sphere();
         var27.dist = var5;
         var27.center = var2.clone().add(var3.getX() * var5, var3.getY() * var5 + 1.5, var3.getZ() * var5);
         var1.sphere = var27;
         var1.stamina -= 20.0;
         World var8 = var0.getWorld();
         var8.playSound(var27.center, Sound.ENTITY_WARDEN_ROAR, 1.0F, 0.5F);
         var8.playSound(var27.center, Sound.BLOCK_BEACON_ACTIVATE, 1.2F, 0.5F);
         mod.msg(var0, "Gravitational Annihilation! Steer it with your gaze: it collapses in 5s.", NamedTextColor.LIGHT_PURPLE);
         return true;
      }
   }

   static boolean godComplex(Player var0, PsychicRing.State var1) {
      double var2 = mod.param(TheringssmppluginMod.Ability.GOD_COMPLEX, "seconds", 30.0);
      var1.godUntil = System.currentTimeMillis() + Math.round(var2 * 1000.0);
      AttributeInstance var4 = var0.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
      if (var4 != null && var1.kbBase < 0.0) {
         var1.kbBase = var4.getBaseValue();
         var4.setBaseValue(1.0);
      }

      World var5 = var0.getWorld();
      Location var6 = var0.getLocation();
      var5.playSound(var6, Sound.ENTITY_WARDEN_ROAR, 1.5F, 0.6F);
      var5.playSound(var6, Sound.BLOCK_BEACON_POWER_SELECT, 1.5F, 0.5F);
      mod.emitParticle(var5, Particle.EXPLOSION_EMITTER, var6.clone().add(0.0, 1.0, 0.0), 1, 0.0, 0.0, 0.0, 0.0);
      ringFx(var5, var6, 3.0, 28, 1.6F);
      ringFx(var5, var6.clone().add(0.0, 1.0, 0.0), 5.0, 36, 1.4F);
      mod.msg(var0, "GOD COMPLEX for " + Math.round(var2) + "s. Cast again to unleash DIVINE JUDGMENT.", NamedTextColor.LIGHT_PURPLE);
      return true;
   }

   static void endGod(Player var0, PsychicRing.State var1) {
      var1.godUntil = 0L;
      if (var1.kbBase >= 0.0) {
         AttributeInstance var2 = var0.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
         if (var2 != null) {
            var2.setBaseValue(var1.kbBase);
         }

         var1.kbBase = -1.0;
      }

      releaseOrbit(var0, var1, false);
   }

   static void startJudgment(Player var0, PsychicRing.State var1) {
      final PsychicRing.Judgment var2 = new PsychicRing.Judgment();
      var2.center = var0.getLocation().add(0.0, 6.5, 0.0);

      for (LivingEntity var4 : var1.held) {
         var2.victims.add(var4);
      }

      List var6 = mod.enemiesNear(var0, var0.getLocation(), 30.0);
      if (var6 != null) {
         Collections.sort(var6, new Comparator<LivingEntity>() {
            public int compare(LivingEntity var1, LivingEntity var2x) {
               return Double.compare(var1.getLocation().distanceSquared(var2.center), var2x.getLocation().distanceSquared(var2.center));
            }
         });

         for (LivingEntity var5 : (Iterable<LivingEntity>)(Iterable<?>)(var6)) {
            if (var2.victims.size() >= 5) {
               break;
            }

            if (var5 != null && !var5.getUniqueId().equals(var0.getUniqueId()) && !var2.victims.contains(var5)) {
               hold(var5);
               if (mod.frozen.containsKey(var5.getUniqueId())) {
                  var2.victims.add(var5);
                  HELD_BY.put(var5.getUniqueId(), var0.getUniqueId());
               }
            }
         }
      }

      var1.held.clear();
      var1.judgment = var2;
      World var8 = var0.getWorld();
      var8.playSound(var2.center, Sound.ENTITY_WARDEN_SONIC_CHARGE, 1.6F, 0.5F);
      var8.playSound(var2.center, Sound.BLOCK_BEACON_POWER_SELECT, 1.6F, 0.5F);
      mod.msg(var0, "DIVINE JUDGMENT!", NamedTextColor.LIGHT_PURPLE);
   }

   static void tickJudgment(Player var0, PsychicRing.State var1) {
      PsychicRing.Judgment var2 = var1.judgment;
      var2.t++;
      World var3 = var0.getWorld();
      var2.center = var0.getLocation().add(0.0, 6.5, 0.0);
      double var4;
      if (var2.t <= 30) {
         var4 = 4.5;
      } else {
         var4 = Math.max(0.5, 4.5 * (1.0 - (var2.t - 30) / 25.0));
      }

      int var6 = 0;

      for (LivingEntity var8 : new ArrayList<>(var2.victims)) {
         if (var8.isValid() && !var8.isDead()) {
            TheringssmppluginMod.Frozen var9 = mod.frozen.get(var8.getUniqueId());
            if (var9 == null) {
               hold(var8);
               var9 = mod.frozen.get(var8.getUniqueId());
               if (var9 == null) {
                  continue;
               }
            }

            var9.until = Math.max(var9.until, System.currentTimeMillis() + 1500L);
            double var10 = (Math.PI * 2) * var6 / Math.max(1, var2.victims.size()) + var2.t * 0.12;
            double var12 = var2.t <= 30 ? Math.min(var4, 0.4 * var2.t) : var4 * 0.6;
            moveAnchor(var9.anchor, var2.center.clone().add(Math.cos(var10) * var12 * 0.6, Math.sin(var10 * 2.0) * 0.5, Math.sin(var10) * var12 * 0.6), 1.3);
            var6++;
         } else {
            var2.victims.remove(var8);
            HELD_BY.remove(var8.getUniqueId());
         }
      }

      for (int var15 = 0; var15 < 18; var15++) {
         double var16 = RANDOM.nextDouble() * Math.PI * 2.0;
         double var17 = (RANDOM.nextDouble() - 0.5) * Math.PI;
         double var18 = var4 + 1.0;
         Location var14 = var2.center
            .clone()
            .add(Math.cos(var16) * Math.cos(var17) * var18, Math.sin(var17) * var18, Math.sin(var16) * Math.cos(var17) * var18);
         mod.emitParticle(var3, 
            Particle.PORTAL,
            var14,
            1,
            (var2.center.getX() - var14.getX()) * 0.3,
            (var2.center.getY() - var14.getY()) * 0.3,
            (var2.center.getZ() - var14.getZ()) * 0.3,
            1.0
         );
      }

      mod.emitParticle(var3, Particle.DUST, var2.center, 10, var4 * 0.4, var4 * 0.4, var4 * 0.4, 0.0, new DustOptions(PSY, 1.6F));
      if (var2.t % 6 == 0) {
         var3.playSound(var2.center, Sound.BLOCK_BEACON_POWER_SELECT, 1.2F, (float)(0.5 + 1.2 * var2.t / 55.0));
      }

      if (var2.t >= 55) {
         detonateJudgment(var0, var1, var2);
      }
   }

   static void detonateJudgment(Player var0, PsychicRing.State var1, PsychicRing.Judgment var2) {
      World var3 = var0.getWorld();
      Location var4 = var2.center.clone();
      ArrayList var5 = new ArrayList<>(var2.victims);
      List var6 = mod.enemiesNear(var0, var4, 14.0);
      RingDamage.hint("Divine Judgment");

      for (LivingEntity var8 : (Iterable<LivingEntity>)(Iterable<?>)(var5)) {
         release(var8);
         mod.abilityDamage(var0, var8, 36.0, TheringssmppluginMod.Ability.GOD_COMPLEX);
         var8.setVelocity(outward(var8.getLocation(), var4, 3.0, 0.9));
      }

      if (var6 != null) {
         for (LivingEntity var11 : (Iterable<LivingEntity>)(Iterable<?>)(var6)) {
            if (var11 != null && !var5.contains(var11) && !var11.getUniqueId().equals(var0.getUniqueId())) {
               mod.abilityDamage(var0, var11, 20.0, TheringssmppluginMod.Ability.GOD_COMPLEX);
               var11.setVelocity(outward(var11.getLocation(), var4, 2.6, 0.8));
            }
         }
      }

      mod.emitParticle(var3, Particle.EXPLOSION_EMITTER, var4, 3, 1.5, 1.0, 1.5, 0.0);
      mod.emitParticle(var3, Particle.END_ROD, var4, 90, 1.0, 1.0, 1.0, 0.6);

      for (byte var10 = 3; var10 <= 15; var10 = (byte)(var10 + 4)) {
         ringFx(var3, var4, var10, 14 + var10 * 4, 1.8F);
      }

      var3.playSound(var4, Sound.ENTITY_GENERIC_EXPLODE, 2.0F, 0.5F);
      var3.playSound(var4, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 2.0F, 0.7F);
      var3.playSound(var4, Sound.ENTITY_WARDEN_ROAR, 1.5F, 0.6F);
      var1.judgment = null;
      releaseOrbit(var0, var1, true);
      endGod(var0, var1);
   }

   static void tickSphere(Player var0, PsychicRing.State var1) {
      PsychicRing.Sphere var2 = var1.sphere;
      var2.t++;
      World var3 = var0.getWorld();
      Location var4 = var0.getEyeLocation();
      Vector var5 = var4.getDirection().clone().normalize();
      moveAnchor(var2.center, var4.clone().add(var5.getX() * var2.dist, var5.getY() * var2.dist + 1.0, var5.getZ() * var2.dist), 0.7);
      long var6 = System.currentTimeMillis();
      if (var2.t % 2 == 0) {
         List var8 = mod.enemiesNear(var0, var2.center, 9.0);
         if (var8 != null) {
            for (LivingEntity var10 : (Iterable<LivingEntity>)(Iterable<?>)(var8)) {
               if (var10 != null && !var10.getUniqueId().equals(var0.getUniqueId()) && !var2.victims.containsKey(var10.getUniqueId()) && !isHeld(var10)) {
                  hold(var10);
                  if (mod.frozen.containsKey(var10.getUniqueId())) {
                     var2.victims.put(var10.getUniqueId(), var10);
                  }
               }
            }
         }
      }

      int var17 = 0;
      int var18 = Math.max(1, var2.victims.size());
      Iterator var19 = var2.victims.values().iterator();

      while (var19.hasNext()) {
         LivingEntity var11 = (LivingEntity)var19.next();
         if (var11.isValid() && !var11.isDead()) {
            TheringssmppluginMod.Frozen var12 = mod.frozen.get(var11.getUniqueId());
            if (var12 == null) {
               hold(var11);
               var12 = mod.frozen.get(var11.getUniqueId());
               if (var12 == null) {
                  var19.remove();
                  continue;
               }
            }

            var12.until = Math.max(var12.until, var6 + 1500L);
            double var13 = (Math.PI * 2) * var17 / var18 + var2.t * 0.05;
            double var15 = 1.2 + var17 % 3 * 0.9;
            moveAnchor(var12.anchor, var2.center.clone().add(Math.cos(var13) * var15, Math.sin(var13 * 1.5 + var17) * 0.8, Math.sin(var13) * var15), 1.1);
            var17++;
         } else {
            var19.remove();
         }
      }

      sphereFx(var3, var2);
      if (var2.t >= 100) {
         detonateSphere(var0, var1, var2);
      }
   }

   static void sphereFx(World var0, PsychicRing.Sphere var1) {
      DustOptions var2 = new DustOptions(PSY, 1.5F);

      for (int var3 = 0; var3 < 28; var3++) {
         double var4 = RANDOM.nextDouble() * Math.PI * 2.0;
         double var6 = Math.asin(RANDOM.nextDouble() * 2.0 - 1.0);
         double var8 = 9.0;
         Location var10 = var1.center.clone().add(Math.cos(var4) * Math.cos(var6) * var8, Math.sin(var6) * var8, Math.sin(var4) * Math.cos(var6) * var8);
         mod.emitParticle(var0, Particle.DUST, var10, 1, 0.0, 0.0, 0.0, 0.0, var2);
      }

      for (int var11 = 0; var11 < 6; var11++) {
         double var12 = RANDOM.nextDouble() * Math.PI * 2.0;
         double var13 = Math.asin(RANDOM.nextDouble() * 2.0 - 1.0);
         double var14 = 8.1;
         Location var15 = var1.center
            .clone()
            .add(Math.cos(var12) * Math.cos(var13) * var14, Math.sin(var13) * var14, Math.sin(var12) * Math.cos(var13) * var14);
         mod.emitParticle(var0, 
            Particle.REVERSE_PORTAL,
            var15,
            0,
            (var1.center.getX() - var15.getX()) * 0.25,
            (var1.center.getY() - var15.getY()) * 0.25,
            (var1.center.getZ() - var15.getZ()) * 0.25,
            1.0
         );
      }

      mod.emitParticle(var0, Particle.SOUL, var1.center, 2, 0.4, 0.4, 0.4, 0.02);
      if (var1.t % 10 == 0) {
         var0.playSound(var1.center, Sound.BLOCK_BEACON_POWER_SELECT, 1.0F, (float)(0.4 + 0.012 * var1.t));
      }
   }

   static void detonateSphere(Player var0, PsychicRing.State var1, PsychicRing.Sphere var2) {
      World var3 = var0.getWorld();
      Location var4 = var2.center.clone();
      ArrayList var5 = new ArrayList<>(var2.victims.values());
      List var6 = mod.enemiesNear(var0, var4, 9.0);
      if (var6 != null) {
         for (LivingEntity var8 : (Iterable<LivingEntity>)(Iterable<?>)(var6)) {
            if (var8 != null && !var5.contains(var8) && !var8.getUniqueId().equals(var0.getUniqueId())) {
               var5.add(var8);
            }
         }
      }

      RingDamage.hint("Gravitational Annihilation");

      for (LivingEntity var11 : (Iterable<LivingEntity>)(Iterable<?>)(var5)) {
         release(var11);
         mod.abilityDamage(var0, var11, 20.0, TheringssmppluginMod.Ability.GRAVITATIONAL_ANNIHILATION);
         var11.setVelocity(outward(var11.getLocation(), var4, 2.4, 0.7));
      }

      mod.emitParticle(var3, Particle.EXPLOSION_EMITTER, var4, 2, 1.0, 1.0, 1.0, 0.0);
      mod.emitParticle(var3, Particle.END_ROD, var4, 60, 0.8, 0.8, 0.8, 0.5);

      for (byte var10 = 2; var10 <= 9; var10 = (byte)(var10 + 3)) {
         ringFx(var3, var4, var10, 12 + var10 * 4, 1.6F);
      }

      var3.playSound(var4, Sound.ENTITY_GENERIC_EXPLODE, 1.8F, 0.6F);
      var3.playSound(var4, Sound.ENTITY_WARDEN_SONIC_CHARGE, 1.2F, 0.5F);
      var1.sphere = null;
   }

   static void tickFlights() {
      Iterator var0 = FLIGHTS.iterator();

      while (var0.hasNext()) {
         PsychicRing.Flight var1 = (PsychicRing.Flight)var0.next();
         var1.age++;
         LivingEntity var2 = var1.victim;
         if (var2.isValid() && !var2.isDead() && var1.age <= 80) {
            Vector var3 = var2.getVelocity();
            double var4 = var3.length();
            Location var6 = var2.getLocation().add(0.0, var2.getHeight() * 0.5, 0.0);
            mod.emitParticle(var2.getWorld(), Particle.DUST, var6, 3, 0.2, 0.3, 0.2, 0.0, new DustOptions(PSY, 1.2F));
            boolean var7 = var1.age >= 3 && (var2.isOnGround() || var4 < var1.startSpeed * 0.35);
            Object var8 = null;
            if (!var7 && var1.age >= 2) {
               List var9 = mod.enemiesNear(var1.thrower, var2.getLocation(), 1.5);
               if (var9 != null) {
                  for (LivingEntity var11 : (Iterable<LivingEntity>)(Iterable<?>)(var9)) {
                     if (var11 != null && var11 != var2 && !var11.getUniqueId().equals(var1.thrower.getUniqueId())) {
                        var7 = true;
                        break;
                     }
                  }
               }
            }

            if (var7) {
               var0.remove();
               World var13 = var2.getWorld();
               RingDamage.hint("Psychic Grasp");
               mod.abilityDamage(var1.thrower, var2, 14.0, TheringssmppluginMod.Ability.PSYCHIC_GRASP);
               List var14 = mod.enemiesNear(var1.thrower, var2.getLocation(), 3.0);
               if (var14 != null) {
                  for (LivingEntity var12 : (Iterable<LivingEntity>)(Iterable<?>)(var14)) {
                     if (var12 != null && var12 != var2 && !var12.getUniqueId().equals(var1.thrower.getUniqueId())) {
                        mod.abilityDamage(var1.thrower, var12, 8.0, TheringssmppluginMod.Ability.PSYCHIC_GRASP);
                        var12.setVelocity(outward(var12.getLocation(), var2.getLocation(), 1.1, 0.4));
                     }
                  }
               }

               mod.emitParticle(var13, Particle.EXPLOSION, var6, 2, 0.3, 0.3, 0.3, 0.0);
               mod.emitParticle(var13, Particle.CRIT, var6, 30, 0.5, 0.5, 0.5, 0.6);
               ringFx(var13, var2.getLocation().add(0.0, 0.2, 0.0), 2.5, 22, 1.5F);
               var13.playSound(var6, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 1.4F, 0.8F);
               var13.playSound(var6, Sound.ENTITY_GENERIC_EXPLODE, 0.8F, 1.2F);
            }
         } else {
            var0.remove();
         }
      }
   }

   static void gatherProjectiles(Player var0, PsychicRing.State var1) {
      if (var1.orbit.size() < 24) {
         Collection var2 = var0.getWorld().getNearbyEntities(var0.getLocation(), 9.0, 9.0, 9.0);
         if (var2 != null) {
            for (Entity var4 : (Iterable<Entity>)(Iterable<?>)(var2)) {
               if (var4 instanceof Projectile && var1.orbit.size() < 24) {
                  Projectile var5 = (Projectile)var4;
                  ProjectileSource var6 = var5.getShooter();
                  if ((!(var6 instanceof Entity) || !((Entity)var6).getUniqueId().equals(var0.getUniqueId())) && !(var5.getVelocity().length() < 0.2)) {
                     boolean var7 = false;

                     for (PsychicRing.Orbit var9 : var1.orbit) {
                        if (var9.entity == var5) {
                           var7 = true;
                           break;
                        }
                     }

                     if (!var7) {
                        var5.setGravity(false);
                        var5.setVelocity(new Vector(0.0, 0.0, 0.0));
                        var1.orbit.add(new PsychicRing.Orbit(var5));
                     }
                  }
               }
            }
         }
      }
   }

   static void tickOrbit(Player var0, PsychicRing.State var1) {
      Location var2 = var0.getLocation();
      Iterator var3 = var1.orbit.iterator();

      while (var3.hasNext()) {
         PsychicRing.Orbit var4 = (PsychicRing.Orbit)var3.next();
         if (var4.entity.isValid() && !var4.entity.isDead()) {
            var4.angle = var4.angle + var4.speed;
            var4.entity.teleport(var2.clone().add(Math.cos(var4.angle) * var4.radius, var4.height, Math.sin(var4.angle) * var4.radius));
            var4.entity.setVelocity(new Vector(0.0, 0.0, 0.0));
         } else {
            var3.remove();
         }
      }
   }

   static void releaseOrbit(Player var0, PsychicRing.State var1, boolean var2) {
      Location var3 = var0.getLocation();

      for (PsychicRing.Orbit var5 : var1.orbit) {
         if (var5.entity.isValid()) {
            var5.entity.setGravity(true);
            if (var2) {
               var5.entity.setVelocity(outward(var5.entity.getLocation(), var3, 2.2, 0.15));
            }
         }
      }

      var1.orbit.clear();
   }

   static void tick() {
      ticker++;
      if (ticker % 20 == 0) {
         scanOwners();
      }

      tickFlights();

      for (Entry var1 : new ArrayList<>(STATES.entrySet())) {
         Player var2 = Bukkit.getPlayer((UUID)var1.getKey());
         PsychicRing.State var3 = (PsychicRing.State)var1.getValue();
         if (var2 != null && var2.isOnline()) {
            try {
               tickPlayer(var2, var3);
            } catch (Throwable var5) {
            }
         }
      }
   }

   static void scanOwners() {
      Collection var0 = Bukkit.getOnlinePlayers();
      if (var0 != null) {
         for (Player var2 : (Iterable<Player>)(Iterable<?>)(new ArrayList(var0))) {
            UUID var3 = var2.getUniqueId();
            boolean var4 = owns(var3);
            PsychicRing.State var5 = STATES.get(var3);
            if (var4 && var5 == null) {
               STATES.put(var3, new PsychicRing.State());
            } else if (!var4 && var5 != null) {
               cleanup(var2, var5);
               STATES.remove(var3);
            }
         }
      }
   }

   static void tickPlayer(Player var0, PsychicRing.State var1) {
      var1.tick++;
      long var2 = System.currentTimeMillis();
      boolean var4 = var1.godUntil > var2;
      if (!var1.held.isEmpty() && !var4) {
         var1.stamina = var1.stamina - 0.15 * var1.held.size();
         if (var1.stamina <= 0.0) {
            var1.stamina = 0.0;
            releaseAll(var1);
            mod.msg(var0, "Your mind gives out: everything slips free!", NamedTextColor.RED);
         }
      } else if (var1.held.isEmpty()) {
         var1.stamina = Math.min(100.0, var1.stamina + 0.3 * (var4 ? 2.0 : 1.0));
      } else {
         var1.stamina = Math.min(100.0, var1.stamina + 0.6);
      }

      tickHeld(var0, var1);
      if (var1.sphere != null) {
         tickSphere(var0, var1);
      }

      if (var1.judgment != null) {
         tickJudgment(var0, var1);
      }

      if (var4) {
         if (var1.tick % 5 == 0 && var1.judgment == null) {
            autoLift(var0, var1);
         }

         if (var1.tick % 2 == 0 && var1.judgment == null) {
            gatherProjectiles(var0, var1);
         }

         tickOrbit(var0, var1);
         if (var1.tick % 4 == 0) {
            godAura(var0);
         }
      } else if (var1.godUntil != 0L && var1.judgment == null) {
         if (!var1.held.isEmpty()) {
            startJudgment(var0, var1);
         } else {
            endGod(var0, var1);
         }
      }

      hover(var0, var1);
      if (var1.tick % 4 == 0) {
         sense(var0, var1);
      }

      if (var1.tick % 5 == 0 && (!var1.held.isEmpty() || var1.stamina < 99.5 || var4 || var1.sphere != null || var1.judgment != null)) {
         var0.sendActionBar(Component.text(statusLine(var1, var4), NamedTextColor.LIGHT_PURPLE));
      }
   }

   static String statusLine(PsychicRing.State var0, boolean var1) {
      int var2 = (int)Math.round(var0.stamina / 100.0 * 20.0);
      StringBuilder var3 = new StringBuilder("Psychic Stamina ");

      for (int var4 = 0; var4 < 20; var4++) {
         var3.append((char)(var4 < var2 ? '█' : '░'));
      }

      var3.append(' ').append(Math.round(var0.stamina));
      if (!var0.held.isEmpty()) {
         var3.append("  Holding ").append(var0.held.size());
      }

      if (var1) {
         var3.append("  GOD COMPLEX");
      }

      return var3.toString();
   }

   static void tickHeld(Player var0, PsychicRing.State var1) {
      if (!var1.held.isEmpty()) {
         Location var2 = var0.getEyeLocation();
         Vector var3 = var2.getDirection().clone().normalize();
         long var4 = System.currentTimeMillis();
         int var6 = var1.held.size();
         int var7 = 0;
         Iterator var8 = var1.held.iterator();

         while (var8.hasNext()) {
            LivingEntity var9 = (LivingEntity)var8.next();
            if (var9.isValid() && !var9.isDead() && var9.getWorld() == var0.getWorld() && !(var9.getLocation().distanceSquared(var2) > 6400.0)) {
               TheringssmppluginMod.Frozen var10 = mod.frozen.get(var9.getUniqueId());
               if (var10 == null) {
                  hold(var9);
                  var10 = mod.frozen.get(var9.getUniqueId());
                  if (var10 == null) {
                     HELD_BY.remove(var9.getUniqueId());
                     var1.holdDist.remove(var9.getUniqueId());
                     var8.remove();
                     continue;
                  }
               }

               var10.until = Math.max(var10.until, var4 + 1500L);
               Double var11 = var1.holdDist.get(var9.getUniqueId());
               double var12 = var11 == null ? 7.0 : var11;
               double var14 = clipReach(var0.getWorld(), var2, var3, var12);
               Location var16 = var2.clone().add(var3.getX() * var14, var3.getY() * var14, var3.getZ() * var14);
               if (var6 > 1) {
                  double var17 = (Math.PI * 2) * var7 / var6 + var1.tick * 0.03;
                  var16.add(Math.cos(var17) * 1.6, Math.sin(var17 * 2.0) * 0.35, Math.sin(var17) * 1.6);
               }

               double var22 = Math.sin((var1.tick + var7 * 17) * 0.11) * 0.12;
               double var19 = var16.getY() + var22 - var9.getHeight() * 0.5;
               Block var21 = var0.getWorld().getBlockAt((int)Math.floor(var16.getX()), (int)Math.floor(var19 + 0.05), (int)Math.floor(var16.getZ()));
               if (!var21.isPassable()) {
                  var19 = Math.floor(var19 + 0.05) + 1.0;
               }

               var16.setY(var19);
               easeAnchor(var10.anchor, var16);
               if (var1.tick % 4 == 0) {
                  line(var0.getWorld(), var2.clone().add(0.0, -0.4, 0.0), var9.getLocation().add(0.0, var9.getHeight() * 0.5, 0.0), 8, 1.0F);
               }

               var7++;
            } else {
               HELD_BY.remove(var9.getUniqueId());
               var1.holdDist.remove(var9.getUniqueId());
               var8.remove();
            }
         }
      }
   }

   static double clipReach(World var0, Location var1, Vector var2, double var3) {
      try {
         RayTraceResult var5 = var0.rayTraceBlocks(var1, var2, var3, FluidCollisionMode.NEVER, true);
         if (var5 != null && var5.getHitPosition() != null) {
            double var6 = var5.getHitPosition().distance(var1.toVector());
            return Math.max(1.5, Math.min(var3, var6 - 0.9));
         }
      } catch (Throwable var8) {
      }

      return var3;
   }

   static void easeAnchor(Location var0, Location var1) {
      double var2 = var1.getX() - var0.getX();
      double var4 = var1.getY() - var0.getY();
      double var6 = var1.getZ() - var0.getZ();
      double var8 = Math.sqrt(var2 * var2 + var4 * var4 + var6 * var6);
      if (var8 < 0.03) {
         var0.setX(var1.getX());
         var0.setY(var1.getY());
         var0.setZ(var1.getZ());
      } else {
         double var10 = Math.min(1.0, var8 * 0.22 + 0.03);
         double var12 = Math.min(1.0, var10 / var8);
         var0.setX(var0.getX() + var2 * var12);
         var0.setY(var0.getY() + var4 * var12);
         var0.setZ(var0.getZ() + var6 * var12);
      }
   }

   static void releaseAll(PsychicRing.State var0) {
      for (LivingEntity var2 : new ArrayList<>(var0.held)) {
         release(var2);
      }

      var0.held.clear();
      var0.holdDist.clear();
   }

   static void autoLift(Player var0, PsychicRing.State var1) {
      if (var1.held.size() < 5) {
         List var2 = mod.enemiesNear(var0, var0.getLocation(), 30.0);
         if (var2 != null && !var2.isEmpty()) {
            final Location var3 = var0.getLocation();
            Collections.sort(var2, new Comparator<LivingEntity>() {
               public int compare(LivingEntity var1, LivingEntity var2x) {
                  return Double.compare(var1.getLocation().distanceSquared(var3), var2x.getLocation().distanceSquared(var3));
               }
            });

            for (LivingEntity var5 : (Iterable<LivingEntity>)(Iterable<?>)(var2)) {
               if (var1.held.size() >= 5) {
                  break;
               }

               if (var5 != null
                  && !var5.getUniqueId().equals(var0.getUniqueId())
                  && !isHeld(var5)
                  && (var1.sphere == null || !var1.sphere.victims.containsKey(var5.getUniqueId()))) {
                  grab(var0, var1, var5, true);
               }
            }
         }
      }
   }

   static void godAura(Player var0) {
      World var1 = var0.getWorld();
      Location var2 = var0.getLocation();
      double var3 = RANDOM.nextDouble() * Math.PI * 2.0;
      DustOptions var5 = new DustOptions(PSY, 1.5F);

      for (int var6 = 0; var6 < 6; var6++) {
         double var7 = var3 + var6 * Math.PI / 3.0;
         mod.emitParticle(var1, 
            Particle.DUST, var2.clone().add(Math.cos(var7) * 1.4, 0.1 + RANDOM.nextDouble() * 2.0, Math.sin(var7) * 1.4), 1, 0.0, 0.0, 0.0, 0.0, var5
         );
      }

      mod.emitParticle(var1, Particle.END_ROD, var2.clone().add(0.0, 2.3, 0.0), 1, 0.3, 0.1, 0.3, 0.01);
   }

   static void hover(Player var0, PsychicRing.State var1) {
      if (!LevitationToggle.enabled(var0)) {
         LevitationToggle.release(var0, var1);
      } else {
         AttributeInstance var2 = var0.getAttribute(Attribute.GRAVITY);
         if (var2 != null) {
            double var3 = var2.getBaseValue();
            if (Math.abs(var3 - var1.lastGravity) > 1.0E-4 && Math.abs(var3 - 0.08) > 1.0E-4) {
               var1.hasLastY = false;
            } else {
               double var5 = var0.getLocation().getY();
               double var7 = 0.0;
               if (var1.hasLastY) {
                  var7 = var5 - var1.lastY;
                  if (Math.abs(var7) > 6.0) {
                     var7 = 0.0;
                  }
               }

               var1.lastY = var5;
               var1.hasLastY = true;
               var1.vy = var1.vy * 0.3 + var7 * 0.7;
               GameMode var9 = var0.getGameMode();
               boolean var10 = isHeld(var0)
                  || var9 == GameMode.SPECTATOR
                  || var0.isFlying()
                  || var0.isGliding()
                  || var0.isSwimming()
                  || var0.isInsideVehicle()
                  || var0.getLocation().getBlock().isLiquid()
                  || climbing(var0);
               if (var10) {
                  setGravity(var2, var1, 0.08);
               } else {
                  double var11 = heightAboveGround(var0);
                  boolean var13 = var11 >= 0.0 && var11 <= 3.5;
                  double var14;
                  if (var0.isSneaking()) {
                     if (var13 && var11 < 0.25) {
                        setGravity(var2, var1, 0.08);
                        return;
                     }

                     var14 = -0.3;
                  } else if (!var13) {
                     var14 = -0.15;
                  } else {
                     var14 = Math.max(-0.15, Math.min(0.12, (0.75 - var11) * 0.06));
                  }

                  double var16 = 0.18 * (var14 - var1.vy) + 0.0204 * var14;
                  setGravity(var2, var1, Math.max(-0.35, Math.min(0.08, -var16)));
               }
            }
         }
      }
   }

   static boolean climbing(Player var0) {
      String var1 = var0.getLocation().getBlock().getType().name();
      return var1.contains("LADDER") || var1.contains("VINE") || var1.contains("SCAFFOLDING") || var1.contains("COBWEB");
   }

   static void setGravity(AttributeInstance var0, PsychicRing.State var1, double var2) {
      if (Math.abs(var0.getBaseValue() - var2) > 1.0E-4) {
         var0.setBaseValue(var2);
         var1.hoverTouched = true;
      }

      var1.lastGravity = var2;
   }

   static double heightAboveGround(Player var0) {
      Location var1 = var0.getLocation();
      World var2 = var0.getWorld();
      int var3 = (int)Math.floor(var1.getX());
      int var4 = (int)Math.floor(var1.getZ());

      for (int var5 = 0; var5 <= 4; var5++) {
         int var6 = (int)Math.floor(var1.getY() - 0.001) - var5;
         Block var7 = var2.getBlockAt(var3, var6, var4);
         if (!var7.isPassable()) {
            return var1.getY() - (var6 + 1);
         }
      }

      return -1.0;
   }

   static void sense(Player var0, PsychicRing.State var1) {
      Location var2 = var0.getLocation();
      String var3 = null;
      double var4 = Double.MAX_VALUE;
      HashSet var6 = new HashSet();

      for (Player var8 : var0.getWorld().getPlayers()) {
         if (!var8.getUniqueId().equals(var0.getUniqueId()) && var8.getGameMode() != GameMode.SPECTATOR && var0.canSee(var8)) {
            double var9 = var8.getLocation().distanceSquared(var2);
            if (!(var9 > 1024.0)) {
               if (var9 < var4) {
                  var4 = var9;
                  var3 = var8.getName();
               }

               var6.add(var8.getUniqueId());
               if (!glowBroken) {
                  try {
                     PsychicRing.Glow.set(var0, var8, true);
                  } catch (Throwable var13) {
                     glowBroken = true;
                  }
               }
            }
         }
      }

      for (UUID var15 : new ArrayList<>(var1.glowSeen)) {
         if (!var6.contains(var15) && !glowBroken) {
            Player var16 = Bukkit.getPlayer(var15);
            if (var16 != null) {
               try {
                  PsychicRing.Glow.set(var0, var16, false);
               } catch (Throwable var12) {
                  glowBroken = true;
               }
            }
         }
      }

      var1.glowSeen.clear();
      var1.glowSeen.addAll(var6);
      if (glowBroken && var3 != null) {
         var0.sendActionBar(Component.text("Psychic Awareness: " + var3 + " " + Math.round(Math.sqrt(var4)) + "m", NamedTextColor.LIGHT_PURPLE));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageEvent var1) {
      try {
         Entity var2 = var1.getEntity();
         if (var2 instanceof Player && var1.getCause().name().equals("FALL") && owns(var2.getUniqueId())) {
            var1.setCancelled(true);
         }
      } catch (Throwable var3) {
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onHit(EntityDamageByEntityEvent var1) {
      try {
         if (HELD_BY.containsKey(var1.getDamager().getUniqueId())) {
            var1.setCancelled(true);
         }
      } catch (Throwable var3) {
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onEffect(EntityPotionEffectEvent var1) {
      try {
         LivingEntity var2 = (LivingEntity)var1.getEntity();
         if (!(var2 instanceof Player) || !owns(var2.getUniqueId())) {
            return;
         }

         String var3 = var1.getAction().name();
         if (!var3.equals("ADDED") && !var3.equals("CHANGED")) {
            return;
         }

         if (var1.getCause().name().equals("COMMAND")) {
            return;
         }

         PotionEffectType var4 = var1.getModifiedType();
         if (var4 == PotionEffectType.SLOWNESS
            || var4 == PotionEffectType.BLINDNESS
            || var4 == PotionEffectType.NAUSEA
            || var4 == PotionEffectType.DARKNESS
            || var4 == PotionEffectType.LEVITATION) {
            var1.setCancelled(true);
         }
      } catch (Throwable var5) {
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent var1) {
      dropPlayer(var1.getPlayer());
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent var1) {
      dropPlayer(var1.getEntity());
   }

   static void dropPlayer(Player var0) {
      try {
         UUID var1 = var0.getUniqueId();
         PsychicRing.State var2 = STATES.get(var1);
         if (var2 != null) {
            cleanup(var0, var2);
            var2.stamina = 100.0;
         }

         HELD_BY.remove(var1);
      } catch (Throwable var3) {
      }
   }

   static void cleanup(Player var0, PsychicRing.State var1) {
      try {
         releaseAll(var1);
         if (var1.sphere != null) {
            for (LivingEntity var3 : var1.sphere.victims.values()) {
               release(var3);
            }

            var1.sphere = null;
         }

         if (var1.judgment != null) {
            for (LivingEntity var11 : var1.judgment.victims) {
               release(var11);
            }

            var1.judgment = null;
         }

         endGod(var0, var1);
         if (!glowBroken) {
            for (UUID var12 : new ArrayList<>(var1.glowSeen)) {
               Player var4 = Bukkit.getPlayer(var12);
               if (var4 != null) {
                  try {
                     PsychicRing.Glow.set(var0, var4, false);
                  } catch (Throwable var6) {
                  }
               }
            }
         }

         var1.glowSeen.clear();
         var1.hasLastY = false;
         var1.vy = 0.0;
         var1.lastGravity = 0.08;
         AttributeInstance var10 = var0.getAttribute(Attribute.GRAVITY);
         if (var10 != null && var1.hoverTouched) {
            var10.setBaseValue(0.08);
         }

         var1.hoverTouched = false;
      } catch (Throwable var7) {
      }
   }

   static void moveAnchor(Location var0, Location var1, double var2) {
      double var4 = var1.getX() - var0.getX();
      double var6 = var1.getY() - var0.getY();
      double var8 = var1.getZ() - var0.getZ();
      double var10 = Math.sqrt(var4 * var4 + var6 * var6 + var8 * var8);
      if (!(var10 <= var2) && !(var10 < 1.0E-6)) {
         double var12 = var2 / var10;
         var0.setX(var0.getX() + var4 * var12);
         var0.setY(var0.getY() + var6 * var12);
         var0.setZ(var0.getZ() + var8 * var12);
      } else {
         var0.setX(var1.getX());
         var0.setY(var1.getY());
         var0.setZ(var1.getZ());
      }
   }

   static Vector outward(Location var0, Location var1, double var2, double var4) {
      Vector var6 = new Vector(var0.getX() - var1.getX(), 0.0, var0.getZ() - var1.getZ());
      if (var6.length() < 0.01) {
         var6 = new Vector(RANDOM.nextDouble() - 0.5, 0.0, RANDOM.nextDouble() - 0.5);
      }

      if (var6.length() < 0.01) {
         var6 = new Vector(1.0, 0.0, 0.0);
      }

      var6.normalize().multiply(var2);
      var6.setY(var4);
      return var6;
   }

   static void line(World var0, Location var1, Location var2, int var3, float var4) {
      DustOptions var5 = new DustOptions(PSY, var4);

      for (int var6 = 0; var6 <= var3; var6++) {
         double var7 = (double)var6 / var3;
         mod.emitParticle(var0, 
            Particle.DUST,
            new Location(
               var0,
               var1.getX() + (var2.getX() - var1.getX()) * var7,
               var1.getY() + (var2.getY() - var1.getY()) * var7,
               var1.getZ() + (var2.getZ() - var1.getZ()) * var7
            ),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            var5
         );
      }
   }

   static void ringFx(World var0, Location var1, double var2, int var4, float var5) {
      DustOptions var6 = new DustOptions(PSY, var5);

      for (int var7 = 0; var7 < var4; var7++) {
         double var8 = (Math.PI * 2) * var7 / var4;
         mod.emitParticle(var0, Particle.DUST, var1.clone().add(Math.cos(var8) * var2, 0.0, Math.sin(var8) * var2), 1, 0.0, 0.0, 0.0, 0.0, var6);
      }
   }

   static final class Flight {
      final LivingEntity victim;
      final Player thrower;
      final double startSpeed;
      int age;

      Flight(LivingEntity var1, Player var2, double var3) {
         this.victim = var1;
         this.thrower = var2;
         this.startSpeed = var3;
      }
   }

   static final class Glow {
      private static boolean ready;
      private static Method getHandle;
      private static Method send;
      private static Field connection;
      private static Constructor<?> dataValue;
      private static Constructor<?> packet;
      private static Object byteSerializer;

      private static void init(Player var0) throws Exception {
         if (!ready) {
            ClassLoader var1 = Bukkit.getServer().getClass().getClassLoader();
            Class var2 = Class.forName("net.minecraft.network.syncher.EntityDataSerializers", true, var1);
            Class var3 = Class.forName("net.minecraft.network.syncher.SynchedEntityData$DataValue", true, var1);
            Class var4 = Class.forName("net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket", true, var1);
            Class var5 = Class.forName("net.minecraft.network.protocol.Packet", true, var1);
            byteSerializer = var2.getField("BYTE").get(null);

            for (Constructor var9 : var3.getConstructors()) {
               if (var9.getParameterCount() == 3) {
                  dataValue = var9;
               }
            }

            packet = var4.getConstructor(int.class, List.class);
            getHandle = var0.getClass().getMethod("getHandle");
            Object var12 = getHandle.invoke(var0);
            connection = var12.getClass().getField("connection");
            Object var13 = connection.get(var12);
            Method[] var14 = var13.getClass().getMethods();
            int var15 = var14.length;
            int var10 = 0;

            while (true) {
               if (var10 < var15) {
                  Method var11 = var14[var10];
                  if (!var11.getName().equals("send")
                     || var11.getParameterCount() != 1
                     || !var11.getParameterTypes()[0].isAssignableFrom(var4)
                     || !var5.isAssignableFrom(var11.getParameterTypes()[0])) {
                     var10++;
                     continue;
                  }

                  send = var11;
               }

               if (dataValue == null || send == null) {
                  throw new IllegalStateException("glow packet unavailable");
               }

               ready = true;
               break;
            }
         }
      }

      static void set(Player var0, Player var1, boolean var2) throws Exception {
         init(var0);
         short var3 = 0;
         if (var1.getFireTicks() > 0) {
            var3 |= 1;
         }

         if (var1.isSneaking()) {
            var3 |= 2;
         }

         if (var1.isSprinting()) {
            var3 |= 8;
         }

         if (var1.isSwimming()) {
            var3 |= 16;
         }

         if (var1.isInvisible()) {
            var3 |= 32;
         }

         if (var2 || var1.isGlowing()) {
            var3 |= 64;
         }

         if (var1.isGliding()) {
            var3 |= 128;
         }

         Object var4 = dataValue.newInstance(0, byteSerializer, (byte)var3);
         Object var5 = packet.newInstance(var1.getEntityId(), Collections.singletonList(var4));
         Object var6 = getHandle.invoke(var0);
         send.invoke(connection.get(var6), var5);
      }
   }

   static final class Judgment {
      Location center;
      int t;
      final List<LivingEntity> victims = new ArrayList<>();
   }

   static final class Orbit {
      final Entity entity;
      double angle;
      final double radius;
      final double height;
      final double speed;

      Orbit(Entity var1) {
         this.entity = var1;
         this.angle = PsychicRing.RANDOM.nextDouble() * Math.PI * 2.0;
         this.radius = 2.4 + PsychicRing.RANDOM.nextDouble() * 1.4;
         this.height = 0.7 + PsychicRing.RANDOM.nextDouble() * 1.5;
         this.speed = 0.1 + PsychicRing.RANDOM.nextDouble() * 0.06;
      }
   }

   static final class Sphere {
      Location center;
      double dist;
      int t;
      final Map<UUID, LivingEntity> victims = new LinkedHashMap<>();
   }

   static final class State {
      double stamina = 100.0;
      final List<LivingEntity> held = new ArrayList<>();
      long godUntil;
      PsychicRing.Sphere sphere;
      PsychicRing.Judgment judgment;
      boolean hoverTouched;
      double kbBase = -1.0;
      final List<PsychicRing.Orbit> orbit = new ArrayList<>();
      int tick;
      final Map<UUID, Double> holdDist = new HashMap<>();
      final Set<UUID> glowSeen = new HashSet<>();
      double lastY;
      boolean hasLastY;
      double vy;
      double lastGravity = 0.08;
   }
}
