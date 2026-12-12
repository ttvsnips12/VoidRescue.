package net.mcreator.theringssmpplugin;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

/**
 * Shadow, Venom, Blood, Crystal and Solar rings. Every number here is a setting in
 * /ringsmodmenu (ring settings for passives, ability settings for each move).
 */
public final class NewRings implements Listener {
   private static final Random R = new Random();
   static TheringssmppluginMod mod;
   static boolean installed;
   static final Map<UUID, Long> ECLIPSE = new HashMap<>();
   static final Map<UUID, Long> PLAGUE = new HashMap<>();
   static final Map<UUID, Long> BLOODMOON = new HashMap<>();
   static final Map<UUID, Long> FORTRESS = new HashMap<>();
   static final Map<UUID, Long> ZENITH = new HashMap<>();
   static final Map<UUID, Long> BARRIER = new HashMap<>();
   static final Map<UUID, List<BlockDisplay>> WORN = new HashMap<>();
   static int ticker;
   static boolean guard;
   static int warned;
   static final Set<EntityType> UNDEAD = EnumSet.of(
      EntityType.ZOMBIE,
      EntityType.SKELETON,
      EntityType.WITHER_SKELETON,
      EntityType.STRAY,
      EntityType.HUSK,
      EntityType.DROWNED,
      EntityType.PHANTOM,
      EntityType.ZOMBIFIED_PIGLIN,
      EntityType.ZOMBIE_VILLAGER,
      EntityType.WITHER,
      EntityType.ZOGLIN,
      EntityType.SKELETON_HORSE,
      EntityType.ZOMBIE_HORSE,
      EntityType.BOGGED
   );
   static final Color SHADOW_C = Color.fromRGB(90, 60, 140);
   static final Color VENOM_C = Color.fromRGB(120, 210, 40);
   static final Color BLOOD_C = Color.fromRGB(170, 10, 30);
   static final Color CRYSTAL_C = Color.fromRGB(110, 130, 255);
   static final Color SOLAR_C = Color.fromRGB(255, 200, 50);

   NewRings() {
   }

   public static void install(TheringssmppluginMod plugin) {
      if (!installed) {
         installed = true;
         mod = plugin;
         LiteFx.install(plugin);
         Bukkit.getPluginManager().registerEvents(new NewRings(), plugin);
         Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            try {
               tick();
            } catch (Throwable t) {
               warn(t);
            }
         }, 20L, 10L);
      }
   }

   static void warn(Throwable t) {
      if (warned++ < 5) {
         mod.getLogger().warning("[new rings] " + t);
      }
   }

   // ---------------------------------------------------------------- settings

   static double rp(TheringssmppluginMod.Ring ring, String key, double def) {
      return mod.ringParam(ring, key, def);
   }

   static double ap(TheringssmppluginMod.Ability ability, String key, double def) {
      return mod.param(ability, key, def);
   }

   /** Seconds from a setting, stretched by the ability's duration multiplier. */
   static double secs(TheringssmppluginMod.Ability ability, String key, double def) {
      return mod.param(ability, key, def) * mod.durMult(ability);
   }

   /** A "level" setting (1 = level I) as a potion amplifier, or -1 when it is turned off (0). */
   static int amp(double level) {
      return (int)Math.round(level) - 1;
   }

   static int ticks(double seconds) {
      return (int)Math.max(1L, Math.round(seconds * 20.0));
   }

   static double pct(double percent) {
      return Math.max(0.0, percent) / 100.0;
   }

   static String hearts(double hp) {
      double h = hp / 2.0;
      return h == Math.rint(h) ? String.valueOf((long)h) : String.valueOf(Math.round(h * 10.0) / 10.0);
   }

   // ---------------------------------------------------------------- helpers

   static boolean has(Player player, TheringssmppluginMod.Ring ring) {
      EnumSet<TheringssmppluginMod.Ring> owned = mod.ownedCache.get(player.getUniqueId());
      return owned != null && owned.contains(ring) && !mod.disabledRings.contains(ring);
   }

   static boolean active(Map<UUID, Long> map, UUID id) {
      Long until = map.get(id);
      if (until == null) {
         return false;
      } else if (System.currentTimeMillis() > until) {
         map.remove(id);
         return false;
      } else {
         return true;
      }
   }

   static long start(Map<UUID, Long> map, Player player, TheringssmppluginMod.Ability ability, double defSeconds) {
      long until = System.currentTimeMillis() + Math.round(secs(ability, "seconds", defSeconds) * 1000.0);
      map.put(player.getUniqueId(), until);
      return until;
   }

   /** Self buff (no swirling particles, icon only). Level 0 = off. */
   static void eff(LivingEntity e, PotionEffectType type, int ticks, int amp) {
      if (amp >= 0) {
         e.addPotionEffect(new PotionEffect(type, ticks, amp, true, false, true));
      }
   }

   /** Debuff on an enemy. Level 0 = off. */
   static void debuff(LivingEntity e, PotionEffectType type, int ticks, int amp) {
      if (amp >= 0 && ticks > 0) {
         e.addPotionEffect(new PotionEffect(type, ticks, amp, false, true, true));
      }
   }

   static double maxHealth(LivingEntity e) {
      AttributeInstance a = e.getAttribute(Attribute.MAX_HEALTH);
      return a != null ? a.getValue() : 20.0;
   }

   static void heal(Player p, double amount) {
      if (amount > 0.0 && !p.isDead()) {
         p.setHealth(Math.min(maxHealth(p), p.getHealth() + amount));
      }
   }

   /** Ability damage: the coded amount is the stock value; the /ringsmodmenu damage setting rescales it. */
   static void dmg(Player owner, LivingEntity target, double amount, TheringssmppluginMod.Ability ability) {
      mod.abilityDamage(owner, target, amount, ability);
   }

   static List<LivingEntity> enemies(Player owner, Location at, double radius) {
      List<LivingEntity> list = mod.enemiesNear(owner, at, radius);
      return list == null ? new ArrayList<>() : list;
   }

   static Vector outward(Location target, Location from, double power, double up) {
      Vector v = new Vector(target.getX() - from.getX(), 0.0, target.getZ() - from.getZ());
      if (v.lengthSquared() < 1.0E-4) {
         v = new Vector(R.nextDouble() - 0.5, 0.0, R.nextDouble() - 0.5);
      }

      if (v.lengthSquared() < 1.0E-4) {
         v = new Vector(1.0, 0.0, 0.0);
      }

      return v.normalize().multiply(power).setY(up);
   }

   static boolean open(World w, double x, double y, double z) {
      return w.getBlockAt((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z)).isPassable()
         && w.getBlockAt((int)Math.floor(x), (int)Math.floor(y + 1.0), (int)Math.floor(z)).isPassable();
   }

   static Location chest(LivingEntity e) {
      return e.getLocation().add(0.0, e.getHeight() * 0.6, 0.0);
   }

   static void wear(Player p, Material material, float width, float height, float lift, Color glow, long ticks) {
      BlockDisplay d = LiteFx.attach(p, material, width, height, lift, glow, ticks);
      if (d != null) {
         WORN.computeIfAbsent(p.getUniqueId(), k -> new ArrayList<>()).add(d);
      }
   }

   static void unwearAll(Player p) {
      List<BlockDisplay> list = WORN.remove(p.getUniqueId());
      if (list != null) {
         for (BlockDisplay d : list) {
            if (d.isValid()) {
               d.remove();
            }
         }
      }
   }

   /** Ultimate start: title, boss bar timer, one shockwave and layered sounds instead of particle rings. */
   static void ultimate(Player p, String name, String sub, NamedTextColor color, BossBar.Color bar, long until, Material wave, Sound sound) {
      LiteFx.title(p, name, sub, color);
      LiteFx.timer(p, name, name, bar, until);
      Location at = p.getLocation();
      LiteFx.shockwave(at, wave, 5.0F, 10);
      LiteFx.sound(at, sound, 1.2F, 0.8F);
      LiteFx.sound(at, Sound.BLOCK_BEACON_ACTIVATE, 1.0F, 0.7F);
   }

   // ---------------------------------------------------------------- passives (every half second)

   static void tick() {
      ticker++;
      long now = System.currentTimeMillis();

      for (Player p : new ArrayList<Player>(Bukkit.getOnlinePlayers())) {
         EnumSet<TheringssmppluginMod.Ring> owned = mod.ownedCache.get(p.getUniqueId());
         if (owned != null && !owned.isEmpty()) {
            try {
               if (has(p, TheringssmppluginMod.Ring.SHADOW)) {
                  shadowTick(p);
               }

               if (has(p, TheringssmppluginMod.Ring.VENOM)) {
                  venomTick(p);
               }

               if (has(p, TheringssmppluginMod.Ring.BLOOD)) {
                  bloodTick(p);
               }

               if (has(p, TheringssmppluginMod.Ring.CRYSTAL)) {
                  crystalTick(p);
               }

               if (has(p, TheringssmppluginMod.Ring.SOLAR)) {
                  solarTick(p, now);
               }
            } catch (Throwable t) {
               warn(t);
            }
         }
      }
   }

   static void shadowTick(Player p) {
      TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.SHADOW;
      if (rp(r, "nightVision", 1.0) >= 1.0) {
         eff(p, PotionEffectType.NIGHT_VISION, 300, 0);
      }

      if (p.isSneaking()) {
         eff(p, PotionEffectType.SPEED, 40, amp(rp(r, "sneakSpeed", 1.0)));
      }

      if (active(ECLIPSE, p.getUniqueId())) {
         TheringssmppluginMod.Ability a = TheringssmppluginMod.Ability.ECLIPSE;
         eff(p, PotionEffectType.INVISIBILITY, 40, 0);
         eff(p, PotionEffectType.SPEED, 40, amp(ap(a, "speedLevel", 2.0)));

         for (LivingEntity e : enemies(p, p.getLocation(), ap(a, "radius", 20.0))) {
            debuff(e, PotionEffectType.DARKNESS, 60, 0);
            debuff(e, PotionEffectType.SLOWNESS, 40, amp(ap(a, "slownessLevel", 1.0)));
         }

         if (ticker % 4 == 0) {
            LiteFx.particles(p.getWorld(), Particle.SQUID_INK, p.getLocation().add(0.0, 0.2, 0.0), 4, 0.4, 0.01);
         }
      }
   }

   static void venomTick(Player p) {
      TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.VENOM;
      double range = rp(r, "paceRange", 10.0);
      if (range > 0.0) {
         for (LivingEntity e : enemies(p, p.getLocation(), range)) {
            if (e.hasPotionEffect(PotionEffectType.POISON)) {
               eff(p, PotionEffectType.SPEED, 40, amp(rp(r, "paceSpeed", 1.0)));
               break;
            }
         }
      }

      if (active(PLAGUE, p.getUniqueId())) {
         TheringssmppluginMod.Ability a = TheringssmppluginMod.Ability.PLAGUE;
         eff(p, PotionEffectType.SPEED, 40, amp(ap(a, "speedLevel", 2.0)));
         eff(p, PotionEffectType.REGENERATION, 40, amp(ap(a, "regenLevel", 1.0)));

         for (LivingEntity e : enemies(p, p.getLocation(), ap(a, "radius", 15.0))) {
            debuff(e, PotionEffectType.POISON, 60, amp(ap(a, "poisonLevel", 2.0)));
            debuff(e, PotionEffectType.WITHER, 40, amp(ap(a, "witherLevel", 1.0)));
         }

         if (ticker % 6 == 0) {
            LiteFx.cloud(p.getLocation(), 2.5F, 30, VENOM_C, 0.05F);
         }
      }
   }

   static void bloodTick(Player p) {
      TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.BLOOD;
      if (p.getHealth() < maxHealth(p) * pct(rp(r, "lowHealth", 50.0))) {
         eff(p, PotionEffectType.SPEED, 40, amp(rp(r, "frenzySpeed", 1.0)));
      }

      if (active(BLOODMOON, p.getUniqueId())) {
         TheringssmppluginMod.Ability a = TheringssmppluginMod.Ability.BLOODMOON;
         eff(p, PotionEffectType.STRENGTH, 40, amp(ap(a, "strengthLevel", 2.0)));
         eff(p, PotionEffectType.RESISTANCE, 40, amp(ap(a, "resistanceLevel", 1.0)));

         for (LivingEntity e : enemies(p, p.getLocation(), ap(a, "radius", 20.0))) {
            debuff(e, PotionEffectType.GLOWING, 40, 0);
         }

         if (ticker % 4 == 0) {
            LiteFx.particles(p.getWorld(), Particle.DAMAGE_INDICATOR, p.getLocation().add(0.0, 1.0, 0.0), 2, 0.3, 0.0);
         }
      }
   }

   static void crystalTick(Player p) {
      TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.CRYSTAL;
      eff(p, PotionEffectType.RESISTANCE, 40, amp(rp(r, "resistanceLevel", 1.0)));
      eff(p, PotionEffectType.HASTE, 40, amp(rp(r, "hasteLevel", 1.0)));
      if (active(FORTRESS, p.getUniqueId())) {
         TheringssmppluginMod.Ability a = TheringssmppluginMod.Ability.DIAMOND_FORTRESS;
         eff(p, PotionEffectType.RESISTANCE, 40, amp(ap(a, "resistanceLevel", 3.0)));
         if (ticker % 2 == 0) {
            boolean hit = false;

            for (LivingEntity e : enemies(p, p.getLocation(), ap(a, "auraRadius", 4.0))) {
               dmg(p, e, 2.0, a);
               e.setVelocity(outward(e.getLocation(), p.getLocation(), 0.7, 0.2));
               hit = true;
            }

            if (hit) {
               LiteFx.sound(p.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_HIT, 0.8F, 1.4F);
            }
         }
      }
   }

   static boolean daylight(Player p) {
      long time = p.getWorld().getTime();
      return time >= 0L && time < 12000L && p.getLocation().getBlock().getLightFromSky() >= 15;
   }

   static void solarTick(Player p, long now) {
      TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.SOLAR;
      if (daylight(p)) {
         eff(p, PotionEffectType.REGENERATION, 40, amp(rp(r, "regenLevel", 1.0)));
         eff(p, PotionEffectType.SPEED, 40, amp(rp(r, "speedLevel", 1.0)));
      }

      if (rp(r, "purify", 1.0) >= 1.0) {
         p.removePotionEffect(PotionEffectType.POISON);
         p.removePotionEffect(PotionEffectType.WITHER);
         p.removePotionEffect(PotionEffectType.BLINDNESS);
         p.removePotionEffect(PotionEffectType.NAUSEA);
         p.removePotionEffect(PotionEffectType.DARKNESS);
      }

      UUID id = p.getUniqueId();
      Long until = ZENITH.get(id);
      if (until != null) {
         TheringssmppluginMod.Ability a = TheringssmppluginMod.Ability.SOLAR_ZENITH;
         if (now > until) {
            ZENITH.remove(id);
            supernova(p);
         } else {
            eff(p, PotionEffectType.REGENERATION, 40, amp(ap(a, "regenLevel", 2.0)));
            eff(p, PotionEffectType.SPEED, 40, amp(ap(a, "speedLevel", 2.0)));
            eff(p, PotionEffectType.STRENGTH, 40, amp(ap(a, "strengthLevel", 1.0)));

            for (LivingEntity e : enemies(p, p.getLocation(), ap(a, "radius", 12.0))) {
               debuff(e, PotionEffectType.GLOWING, 40, 0);
               if (ticker % 2 == 0) {
                  // 1 heart a second at stock; scales with the Solar Zenith damage setting (stock 6 = the Supernova).
                  dmg(p, e, 2.0, a);
               }
            }
         }
      }
   }

   static void supernova(Player p) {
      TheringssmppluginMod.Ability a = TheringssmppluginMod.Ability.SOLAR_ZENITH;
      World w = p.getWorld();
      Location at = p.getLocation().add(0.0, 1.0, 0.0);
      double radius = ap(a, "novaRadius", 10.0);

      for (LivingEntity e : enemies(p, at, radius)) {
         dmg(p, e, 12.0, a);
         e.setVelocity(outward(e.getLocation(), at, 2.0, 0.6));
      }

      unwearAll(p);
      LiteFx.pop(at, Material.SHROOMLIGHT, 3.0F, 12, SOLAR_C);
      LiteFx.shockwave(p.getLocation(), Material.YELLOW_STAINED_GLASS, (float)radius, 12);
      LiteFx.particles(w, Particle.EXPLOSION_EMITTER, at, 1, 0.0, 0.0);
      LiteFx.sound(at, Sound.ENTITY_GENERIC_EXPLODE, 1.6F, 1.2F);
      LiteFx.sound(at, Sound.BLOCK_BEACON_DEACTIVATE, 1.4F, 1.2F);
      LiteFx.stopTimer(p, "SOLAR ZENITH");
   }

   // ---------------------------------------------------------------- events

   @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
   public void onDamage(EntityDamageByEntityEvent event) {
      if (!guard) {
         try {
            Entity victim = event.getEntity();
            Entity damager = event.getDamager();
            Player attackerPlayer = null;
            LivingEntity attacker = null;
            boolean melee = false;
            boolean projectile = false;
            if (damager instanceof LivingEntity living) {
               attacker = living;
               melee = true;
            } else if (damager instanceof Projectile proj) {
               projectile = true;
               ProjectileSource src = proj.getShooter();
               if (src instanceof LivingEntity living) {
                  attacker = living;
               }
            }

            if (attacker instanceof Player pl) {
               attackerPlayer = pl;
            }

            double mult = 1.0;
            if (attackerPlayer != null && victim instanceof LivingEntity target && !mod.isFriend(attackerPlayer, target)) {
               UUID aid = attackerPlayer.getUniqueId();
               if (melee && has(attackerPlayer, TheringssmppluginMod.Ring.SHADOW)) {
                  Vector look = attackerPlayer.getEyeLocation().getDirection();
                  Vector facing = target.getLocation().getDirection();
                  if (look.getX() * facing.getX() + look.getZ() * facing.getZ() > 0.5) {
                     double bonus = active(ECLIPSE, aid)
                        ? ap(TheringssmppluginMod.Ability.ECLIPSE, "backstabBonus", 100.0)
                        : rp(TheringssmppluginMod.Ring.SHADOW, "backstabBonus", 40.0);
                     mult *= 1.0 + pct(bonus);
                     LiteFx.sound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 0.8F, 0.6F);
                  }
               }

               if (melee && has(attackerPlayer, TheringssmppluginMod.Ring.VENOM)) {
                  TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.VENOM;
                  debuff(target, PotionEffectType.POISON, ticks(rp(r, "touchSeconds", 4.0)), amp(rp(r, "touchPoisonLevel", 1.0)));
               }

               if (has(attackerPlayer, TheringssmppluginMod.Ring.SOLAR) && UNDEAD.contains(target.getType())) {
                  mult *= 1.0 + pct(rp(TheringssmppluginMod.Ring.SOLAR, "undeadBonus", 30.0));
               }
            }

            if (victim instanceof Player hurt) {
               UUID vid = hurt.getUniqueId();
               if (has(hurt, TheringssmppluginMod.Ring.SHADOW)
                  && hurt.getLocation().getBlock().getLightLevel() < rp(TheringssmppluginMod.Ring.SHADOW, "darkLight", 7.0)) {
                  mult *= 1.0 - pct(rp(TheringssmppluginMod.Ring.SHADOW, "darkReduction", 15.0));
               }

               if (has(hurt, TheringssmppluginMod.Ring.BLOOD)) {
                  TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.BLOOD;
                  if (hurt.getHealth() < maxHealth(hurt) * pct(rp(r, "lowHealth", 50.0))) {
                     mult *= 1.0 - pct(rp(r, "resolveReduction", 10.0));
                  }
               }

               if (has(hurt, TheringssmppluginMod.Ring.VENOM) && attacker != null && attacker != hurt) {
                  TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.VENOM;
                  if (R.nextDouble() < pct(rp(r, "bloodChance", 25.0))) {
                     debuff(attacker, PotionEffectType.POISON, ticks(rp(r, "bloodSeconds", 3.0)), amp(rp(r, "bloodPoisonLevel", 1.0)));
                  }
               }

               if (has(hurt, TheringssmppluginMod.Ring.CRYSTAL)) {
                  TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.CRYSTAL;
                  if (projectile) {
                     mult *= 1.0 - pct(rp(r, "projectileReduction", 30.0));
                  }

                  if (active(BARRIER, vid)) {
                     mult *= 1.0 - pct(ap(TheringssmppluginMod.Ability.SHARD_BARRIER, "reduction", 60.0));
                  }

                  boolean fortress = active(FORTRESS, vid);
                  if (fortress) {
                     mult *= 1.0 - pct(ap(TheringssmppluginMod.Ability.DIAMOND_FORTRESS, "reduction", 70.0));
                  }

                  double taken = event.getDamage() * Math.max(0.0, mult);
                  if (attacker != null && attacker != hurt && melee) {
                     double reflect = fortress
                        ? taken * pct(ap(TheringssmppluginMod.Ability.DIAMOND_FORTRESS, "reflectPercent", 50.0))
                        : (R.nextDouble() < pct(rp(r, "reflectChance", 20.0)) ? taken * pct(rp(r, "reflectPercent", 30.0)) : 0.0);
                     if (reflect > 0.0) {
                        guard = true;

                        try {
                           attacker.damage(reflect, hurt);
                        } finally {
                           guard = false;
                        }

                        LiteFx.sound(hurt.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 1.0F, 1.6F);
                        LiteFx.particles(hurt.getWorld(), Particle.CRIT, chest(attacker), 4, 0.3, 0.2);
                     }
                  }
               }
            }

            if (mult != 1.0) {
               event.setDamage(event.getDamage() * Math.max(0.0, mult));
            }

            if (attackerPlayer != null && has(attackerPlayer, TheringssmppluginMod.Ring.BLOOD) && !attackerPlayer.equals(victim)) {
               double steal = active(BLOODMOON, attackerPlayer.getUniqueId())
                  ? ap(TheringssmppluginMod.Ability.BLOODMOON, "lifesteal", 50.0)
                  : rp(TheringssmppluginMod.Ring.BLOOD, "lifesteal", 15.0);
               heal(attackerPlayer, event.getDamage() * pct(steal));
            }
         } catch (Throwable t) {
            warn(t);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
   public void onDeath(EntityDeathEvent event) {
      try {
         Player killer = event.getEntity().getKiller();
         if (killer != null && has(killer, TheringssmppluginMod.Ring.BLOOD)) {
            TheringssmppluginMod.Ring r = TheringssmppluginMod.Ring.BLOOD;
            eff(killer, PotionEffectType.STRENGTH, ticks(rp(r, "killStrengthSeconds", 5.0)), amp(rp(r, "killStrengthLevel", 1.0)));
            heal(killer, rp(r, "killHealHearts", 2.0) * 2.0);
            LiteFx.sound(killer.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1.0F, 1.2F);
         }
      } catch (Throwable t) {
         warn(t);
      }
   }

   @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
   public void onEffect(EntityPotionEffectEvent event) {
      try {
         if (event.getEntity() instanceof Player p && has(p, TheringssmppluginMod.Ring.VENOM)) {
            String action = event.getAction().name();
            if ((action.equals("ADDED") || action.equals("CHANGED"))
               && !event.getCause().name().equals("COMMAND")
               && event.getModifiedType() == PotionEffectType.POISON) {
               event.setCancelled(true);
               eff(p, PotionEffectType.REGENERATION, 60, amp(rp(TheringssmppluginMod.Ring.VENOM, "antivenomRegen", 1.0)));
            }
         }
      } catch (Throwable t) {
         warn(t);
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      unwearAll(event.getPlayer());
   }

   // ---------------------------------------------------------------- abilities

   public static boolean cast(TheringssmppluginMod plugin, Player p, TheringssmppluginMod.Ability a) {
      try {
         switch (a.name()) {
            case "SHADOWSTEP":
               return shadowstep(p, a);
            case "VEIL_OF_NIGHT":
               return veil(p, a);
            case "ECLIPSE": {
               long until = start(ECLIPSE, p, a, 30.0);
               ultimate(p, "ECLIPSE", "Darkness falls on everyone near you", NamedTextColor.DARK_PURPLE, BossBar.Color.PURPLE, until, Material.BLACK_STAINED_GLASS, Sound.ENTITY_WARDEN_EMERGE);
               return true;
            }
            case "VENOM_SPIT":
               return spit(p, a);
            case "TOXIC_CLOUD":
               return cloud(p, a);
            case "PLAGUE": {
               long until = start(PLAGUE, p, a, 30.0);
               ultimate(p, "PLAGUE", "Everything near you sickens", NamedTextColor.DARK_GREEN, BossBar.Color.GREEN, until, Material.LIME_STAINED_GLASS, Sound.ENTITY_WITHER_AMBIENT);
               return true;
            }
            case "BLOOD_PACT":
               return pact(p, a);
            case "CRIMSON_LASH":
               return lash(p, a);
            case "BLOODMOON": {
               long until = start(BLOODMOON, p, a, 30.0);
               ultimate(p, "BLOODMOON", "Your hits feed you", NamedTextColor.DARK_RED, BossBar.Color.RED, until, Material.RED_STAINED_GLASS, Sound.ENTITY_WARDEN_ROAR);
               return true;
            }
            case "SHARD_BARRIER":
               return barrier(p, a);
            case "PRISM_BURST":
               return prism(p, a);
            case "DIAMOND_FORTRESS":
               return fortress(p, a);
            case "RADIANT_FLASH":
               return flash(p, a);
            case "HEALING_LIGHT":
               return light(p, a);
            case "SOLAR_ZENITH": {
               long until = start(ZENITH, p, a, 30.0);
               ultimate(p, "SOLAR ZENITH", "The sun answers you", NamedTextColor.GOLD, BossBar.Color.YELLOW, until, Material.YELLOW_STAINED_GLASS, Sound.ITEM_TOTEM_USE);
               wear(p, Material.SHROOMLIGHT, 0.6F, 0.6F, 2.3F, SOLAR_C, ticks((until - System.currentTimeMillis()) / 1000.0));
               return true;
            }
            default:
               return false;
         }
      } catch (Throwable t) {
         warn(t);
         return false;
      }
   }

   static boolean shadowstep(Player p, TheringssmppluginMod.Ability a) {
      World w = p.getWorld();
      Location from = p.getLocation();
      LivingEntity target = mod.targetInSight(p, ap(a, "range", 20.0));
      Location dest;
      if (target != null) {
         Location t = target.getLocation();
         Vector f = t.getDirection();
         double fx = f.getX();
         double fz = f.getZ();
         double len = Math.hypot(fx, fz);
         if (len < 1.0E-4) {
            fx = 0.0;
            fz = 1.0;
            len = 1.0;
         }

         dest = new Location(w, t.getX() - fx / len * 1.6, t.getY(), t.getZ() - fz / len * 1.6);
         dest.setDirection(new Vector(t.getX() - dest.getX(), 0.0, t.getZ() - dest.getZ()));
      } else {
         Vector look = p.getEyeLocation().getDirection();
         double lx = look.getX();
         double lz = look.getZ();
         double len = Math.hypot(lx, lz);
         if (len < 1.0E-4) {
            mod.msg(p, "Nowhere to step.", NamedTextColor.GRAY);
            return false;
         }

         lx /= len;
         lz /= len;
         double best = 0.0;
         double max = ap(a, "blink", 10.0);

         for (double d = 1.0; d <= max && open(w, from.getX() + lx * d, from.getY(), from.getZ() + lz * d); d++) {
            best = d;
         }

         if (best < 2.0) {
            mod.msg(p, "Blocked: no room to step.", NamedTextColor.GRAY);
            return false;
         }

         dest = new Location(w, from.getX() + lx * best, from.getY(), from.getZ() + lz * best);
         dest.setDirection(look);
      }

      if (!open(w, dest.getX(), dest.getY(), dest.getZ())) {
         dest.add(0.0, 1.0, 0.0);
         if (!open(w, dest.getX(), dest.getY(), dest.getZ())) {
            mod.msg(p, "No room to appear there.", NamedTextColor.GRAY);
            return false;
         }
      }

      LiteFx.pop(from.clone().add(0.0, 1.0, 0.0), Material.BLACK_CONCRETE, 0.9F, 8, SHADOW_C);
      LiteFx.particles(w, Particle.SQUID_INK, from.clone().add(0.0, 1.0, 0.0), 6, 0.3, 0.02);
      p.teleport(dest);
      LiteFx.particles(w, Particle.REVERSE_PORTAL, dest.clone().add(0.0, 1.0, 0.0), 8, 0.3, 0.05);
      eff(p, PotionEffectType.INVISIBILITY, ticks(secs(a, "invisSeconds", 2.0)), 0);
      eff(p, PotionEffectType.SPEED, ticks(secs(a, "speedSeconds", 3.0)), amp(ap(a, "speedLevel", 2.0)));
      LiteFx.sound(from, Sound.ENTITY_ENDERMAN_TELEPORT, 0.6F, 0.6F);
      LiteFx.sound(dest, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.0F, 1.4F);
      return true;
   }

   static boolean veil(Player p, TheringssmppluginMod.Ability a) {
      Location at = p.getLocation();
      double radius = ap(a, "radius", 8.0);
      int blind = ticks(secs(a, "blindSeconds", 4.0));

      for (LivingEntity e : enemies(p, at, radius)) {
         debuff(e, PotionEffectType.BLINDNESS, blind, 0);
         debuff(e, PotionEffectType.SLOWNESS, blind, amp(ap(a, "slownessLevel", 2.0)));
      }

      int self = ticks(secs(a, "seconds", 5.0));
      eff(p, PotionEffectType.INVISIBILITY, self, 0);
      eff(p, PotionEffectType.SPEED, self, amp(ap(a, "speedLevel", 2.0)));
      LiteFx.cloud(at, (float)Math.min(radius, 8.0), 40, Color.fromRGB(25, 15, 35), 0.1F);
      LiteFx.shockwave(at, Material.BLACK_STAINED_GLASS, (float)radius, 8);
      LiteFx.sound(at, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.2F, 0.6F);
      LiteFx.sound(at, Sound.ENTITY_PHANTOM_FLAP, 1.0F, 0.6F);
      return true;
   }

   static boolean spit(Player p, TheringssmppluginMod.Ability a) {
      LivingEntity target = mod.targetInSight(p, ap(a, "range", 25.0));
      if (target == null) {
         mod.msg(p, "No target in sight.", NamedTextColor.GRAY);
         return false;
      } else {
         dmg(p, target, 4.0, a);
         debuff(target, PotionEffectType.POISON, ticks(secs(a, "poisonSeconds", 6.0)), amp(ap(a, "poisonLevel", 3.0)));
         debuff(target, PotionEffectType.SLOWNESS, ticks(secs(a, "slowSeconds", 3.0)), amp(ap(a, "slowLevel", 1.0)));
         LiteFx.beam(p.getEyeLocation().add(0.0, -0.3, 0.0), chest(target), Material.LIME_STAINED_GLASS, 0.18F, 8, VENOM_C);
         LiteFx.particles(target.getWorld(), Particle.ITEM_SLIME, chest(target), 8, 0.3, 0.05);
         LiteFx.sound(p.getLocation(), Sound.ENTITY_LLAMA_SPIT, 1.0F, 0.8F);
         LiteFx.sound(target.getLocation(), Sound.BLOCK_SLIME_BLOCK_HIT, 1.0F, 0.8F);
         return true;
      }
   }

   static boolean cloud(Player p, TheringssmppluginMod.Ability a) {
      Vector look = p.getEyeLocation().getDirection();
      double radius = ap(a, "radius", 6.0);
      double ahead = ap(a, "distance", 4.0);
      Location center = p.getLocation().add(look.getX() * ahead, 0.0, look.getZ() * ahead);
      int duration = ticks(secs(a, "seconds", 5.0));
      int poison = amp(ap(a, "poisonLevel", 2.0));
      int weak = amp(ap(a, "weaknessLevel", 1.0));
      LiteFx.cloud(center, (float)radius, duration, VENOM_C, 0.0F);
      LiteFx.sound(center, Sound.BLOCK_BREWING_STAND_BREW, 1.2F, 0.6F);
      LiteFx.sound(center, Sound.ENTITY_GENERIC_EXTINGUISH_FIRE, 0.8F, 0.6F);
      UUID owner = p.getUniqueId();
      int[] age = new int[]{0};
      Bukkit.getScheduler().runTaskTimer(mod, task -> {
         Player caster = Bukkit.getPlayer(owner);
         if (caster == null || age[0] > duration) {
            task.cancel();
         } else {
            age[0] += 10;

            try {
               for (LivingEntity e : enemies(caster, center, radius)) {
                  debuff(e, PotionEffectType.POISON, 60, poison);
                  debuff(e, PotionEffectType.WEAKNESS, 60, weak);
               }
            } catch (Throwable t) {
               warn(t);
               task.cancel();
            }
         }
      }, 0L, 10L);
      return true;
   }

   static boolean pact(Player p, TheringssmppluginMod.Ability a) {
      double cost = ap(a, "costHearts", 3.0) * 2.0;
      double hp = p.getHealth();
      if (hp <= cost + 2.0) {
         mod.msg(p, "Too weak for a blood pact (need more than " + hearts(cost + 2.0) + " hearts).", NamedTextColor.RED);
         return false;
      } else {
         p.setHealth(hp - cost);
         int t = ticks(secs(a, "seconds", 10.0));
         eff(p, PotionEffectType.STRENGTH, t, amp(ap(a, "strengthLevel", 2.0)));
         eff(p, PotionEffectType.SPEED, t, amp(ap(a, "speedLevel", 2.0)));
         LiteFx.pop(p.getLocation().add(0.0, 1.0, 0.0), Material.REDSTONE_BLOCK, 1.1F, 10, BLOOD_C);
         LiteFx.particles(p.getWorld(), Particle.DAMAGE_INDICATOR, p.getLocation().add(0.0, 1.0, 0.0), 6, 0.3, 0.1);
         LiteFx.sound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1.2F, 0.8F);
         LiteFx.sound(p.getLocation(), Sound.ENTITY_WARDEN_ATTACK_IMPACT, 0.8F, 0.7F);
         return true;
      }
   }

   static boolean lash(Player p, TheringssmppluginMod.Ability a) {
      double range = ap(a, "range", 12.0);
      LivingEntity target = mod.targetInSight(p, range);
      if (target == null) {
         mod.msg(p, "No target within " + Math.round(range) + " blocks.", NamedTextColor.GRAY);
         return false;
      } else {
         dmg(p, target, 10.0, a);
         heal(p, ap(a, "healHearts", 3.0) * 2.0);
         LiteFx.beam(p.getEyeLocation().add(0.0, -0.3, 0.0), chest(target), Material.REDSTONE_BLOCK, 0.12F, 7, BLOOD_C);
         LiteFx.particles(target.getWorld(), Particle.DAMAGE_INDICATOR, chest(target), 5, 0.3, 0.1);
         LiteFx.sound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
         LiteFx.sound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 0.6F);
         return true;
      }
   }

   static boolean barrier(Player p, TheringssmppluginMod.Ability a) {
      long until = start(BARRIER, p, a, 5.0);
      wear(p, Material.LIGHT_BLUE_STAINED_GLASS, 1.6F, 0.06F, 0.02F, CRYSTAL_C, ticks((until - System.currentTimeMillis()) / 1000.0));
      LiteFx.sound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.2F, 1.2F);
      LiteFx.sound(p.getLocation(), Sound.BLOCK_GLASS_PLACE, 1.0F, 1.4F);
      mod.msg(p, "Shard Barrier: incoming damage cut by " + Math.round(ap(a, "reduction", 60.0)) + "%.", NamedTextColor.BLUE);
      return true;
   }

   static boolean prism(Player p, TheringssmppluginMod.Ability a) {
      Location at = p.getLocation().add(0.0, 1.0, 0.0);
      double radius = ap(a, "radius", 7.0);
      int slow = ticks(secs(a, "slowSeconds", 2.0));

      for (LivingEntity e : enemies(p, at, radius)) {
         dmg(p, e, 6.0, a);
         e.setVelocity(outward(e.getLocation(), at, 1.4, 0.5));
         debuff(e, PotionEffectType.SLOWNESS, slow, 0);
      }

      eff(p, PotionEffectType.ABSORPTION, ticks(secs(a, "absorptionSeconds", 6.0)), amp(ap(a, "absorptionLevel", 2.0)));
      LiteFx.pop(at, Material.AMETHYST_BLOCK, 1.6F, 10, CRYSTAL_C);
      LiteFx.shockwave(p.getLocation(), Material.LIGHT_BLUE_STAINED_GLASS, (float)radius, 8);
      LiteFx.particles(p.getWorld(), Particle.END_ROD, at, 8, 0.6, 0.15);
      LiteFx.sound(at, Sound.BLOCK_AMETHYST_BLOCK_BREAK, 1.5F, 0.8F);
      LiteFx.sound(at, Sound.BLOCK_GLASS_BREAK, 1.0F, 1.2F);
      return true;
   }

   static boolean fortress(Player p, TheringssmppluginMod.Ability a) {
      long until = start(FORTRESS, p, a, 30.0);
      int t = ticks((until - System.currentTimeMillis()) / 1000.0);
      eff(p, PotionEffectType.ABSORPTION, t, amp(ap(a, "absorptionLevel", 4.0)));
      eff(p, PotionEffectType.SLOWNESS, t, amp(ap(a, "slownessLevel", 1.0)));
      wear(p, Material.LIGHT_BLUE_STAINED_GLASS, 2.2F, 0.06F, 0.02F, CRYSTAL_C, t);
      wear(p, Material.AMETHYST_CLUSTER, 0.5F, 0.5F, 2.15F, CRYSTAL_C, t);
      ultimate(p, "DIAMOND FORTRESS", "Nearly unbreakable, and it hurts to touch", NamedTextColor.AQUA, BossBar.Color.BLUE, until, Material.DIAMOND_BLOCK, Sound.BLOCK_AMETHYST_BLOCK_RESONATE);
      return true;
   }

   static boolean flash(Player p, TheringssmppluginMod.Ability a) {
      Location at = p.getLocation().add(0.0, 1.0, 0.0);
      double radius = ap(a, "radius", 10.0);
      int blind = ticks(secs(a, "blindSeconds", 3.0));
      int glow = ticks(secs(a, "glowSeconds", 5.0));

      for (LivingEntity e : enemies(p, at, radius)) {
         debuff(e, PotionEffectType.BLINDNESS, blind, 0);
         debuff(e, PotionEffectType.GLOWING, glow, 0);
      }

      eff(p, PotionEffectType.SPEED, ticks(secs(a, "speedSeconds", 3.0)), amp(ap(a, "speedLevel", 2.0)));
      LiteFx.pop(at, Material.GLOWSTONE, 1.8F, 8, SOLAR_C);
      LiteFx.shockwave(p.getLocation(), Material.YELLOW_STAINED_GLASS, (float)radius, 8);
      LiteFx.sound(at, Sound.BLOCK_BEACON_POWER_SELECT, 1.4F, 1.6F);
      LiteFx.sound(at, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0F, 1.4F);
      return true;
   }

   static boolean light(Player p, TheringssmppluginMod.Ability a) {
      if (p.getHealth() >= maxHealth(p) - 0.01) {
         mod.msg(p, "You are already at full health.", NamedTextColor.GRAY);
         return false;
      } else {
         heal(p, ap(a, "healHearts", 5.0) * 2.0);
         eff(p, PotionEffectType.REGENERATION, ticks(secs(a, "regenSeconds", 5.0)), amp(ap(a, "regenLevel", 2.0)));
         Location feet = p.getLocation();
         LiteFx.beam(feet.clone().add(0.0, 6.0, 0.0), feet, Material.YELLOW_STAINED_GLASS, 0.9F, 14, SOLAR_C);
         LiteFx.particles(p.getWorld(), Particle.HAPPY_VILLAGER, feet.clone().add(0.0, 1.0, 0.0), 8, 0.4, 0.0);
         LiteFx.sound(feet, Sound.BLOCK_BEACON_POWER_SELECT, 1.0F, 1.8F);
         LiteFx.sound(feet, Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
         return true;
      }
   }
}
