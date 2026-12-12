package net.mcreator.theringssmpplugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Damage bookkeeping for ring abilities.
 *
 * Every damaging ability has a "stock" damage in hearts that matches what the code actually deals.
 * The /ringsmodmenu damage setting is the exact number of hearts the ability should deal, so the
 * coded amount is multiplied by (menu hearts / stock hearts) and then by the global damage multiplier.
 * Abilities with a stock of 0 don't deal direct damage (buffs, movement, crowd control).
 */
public final class RingDamage {
   private static final long HINT_WINDOW_NANOS = 500000000L;
   private static final Map<String, Double> STOCK_HEARTS = new HashMap<>();
   private static String hintKey;
   private static long hintAt;
   private static UUID pendingVictim;
   private static String pendingName;

   static {
      // Verdant
      STOCK_HEARTS.put("EARTHQUAKE", 1.5);
      // Cryo
      STOCK_HEARTS.put("ICE_AGE", 5.0);
      // Time
      STOCK_HEARTS.put("TIME_PRISON", 1.0);
      // Tide (Whirlpool is the total over the whole pull)
      STOCK_HEARTS.put("WHIRLPOOL", 6.0);
      STOCK_HEARTS.put("TSUNAMI", 6.0);
      // Volcanic (Meteor Fall is the biggest meteor; smaller ones scale with it)
      STOCK_HEARTS.put("FIRE_SHOT", 1.0);
      STOCK_HEARTS.put("METEOR_FALL", 6.0);
      // Cyclone (Tornado is the most it can deal to one enemy)
      STOCK_HEARTS.put("GUST", 3.0);
      STOCK_HEARTS.put("WIND_DASH", 4.0);
      STOCK_HEARTS.put("TORNADO", 6.0);
      // Hex (Spirit Realm is a basic mob hit; stronger mobs scale with it)
      STOCK_HEARTS.put("SPIRIT_REALM", 1.5);
      // Titan
      STOCK_HEARTS.put("PROTEIN_SHAKE", 5.0);
      // Surge
      STOCK_HEARTS.put("FLASH_STEP", 2.0);
      STOCK_HEARTS.put("IM_FASTER", 3.0);
      // Fortune
      STOCK_HEARTS.put("EXP_THROW", 3.0);
      STOCK_HEARTS.put("GAMBLING_RUSH", 6.0);
      // Pomni (Pounce; Screech and Glitch Step scale with it)
      STOCK_HEARTS.put("ABSTRACTION", 4.0);
      // Psychic (thrown enemy, sphere collapse, Divine Judgment)
      STOCK_HEARTS.put("PSYCHIC_GRASP", 7.0);
      STOCK_HEARTS.put("GRAVITATIONAL_ANNIHILATION", 10.0);
      STOCK_HEARTS.put("GOD_COMPLEX", 18.0);
      // Venom
      STOCK_HEARTS.put("VENOM_SPIT", 2.0);
      // Blood
      STOCK_HEARTS.put("CRIMSON_LASH", 5.0);
      // Crystal (Diamond Fortress is the thorn aura, per second)
      STOCK_HEARTS.put("PRISM_BURST", 3.0);
      STOCK_HEARTS.put("DIAMOND_FORTRESS", 1.0);
      // Solar (Solar Zenith is the closing Supernova; the burn each second scales with it)
      STOCK_HEARTS.put("SOLAR_ZENITH", 6.0);
   }

   private RingDamage() {
   }

   public static void hint(String key) {
      hintKey = key;
      hintAt = System.nanoTime();
   }

   private static boolean hintFresh() {
      return hintKey != null && System.nanoTime() - hintAt < HINT_WINDOW_NANOS;
   }

   static TheringssmppluginMod.Ability lookup(String key) {
      if (key == null) {
         return null;
      } else {
         String k = key.trim();
         for (TheringssmppluginMod.Ability a : TheringssmppluginMod.Ability.values()) {
            if (a.name().equalsIgnoreCase(k)
               || a.name().equalsIgnoreCase(k.replace(' ', '_'))
               || a.displayName.replace(" (Ultimate)", "").trim().equalsIgnoreCase(k)) {
               return a;
            }
         }

         return null;
      }
   }

   private static TheringssmppluginMod.Ability hintAbility() {
      return hintFresh() ? lookup(hintKey) : null;
   }

   /** Stock damage in hearts for an ability (0 = it deals no direct damage). */
   public static double defaultHearts(TheringssmppluginMod mod, TheringssmppluginMod.Ability ability) {
      if (ability == null) {
         return 0.0;
      } else {
         String name = ability.name();
         if (name.equals("CURSE")) {
            return Math.max(0.0, mod.param(ability, "hearts", 1.5));
         } else if (name.equals("WILT")) {
            return Math.max(0.0, mod.param(ability, "hearts", 2.0));
         } else {
            Double v = STOCK_HEARTS.get(name);
            return v == null ? 0.0 : v;
         }
      }
   }

   public static boolean dealsDamage(TheringssmppluginMod mod, TheringssmppluginMod.Ability ability) {
      return defaultHearts(mod, ability) > 0.0;
   }

   public static double scale(TheringssmppluginMod mod, double amount, TheringssmppluginMod.Ability ability) {
      try {
         TheringssmppluginMod.Ability a = ability != null ? ability : hintAbility();
         return a == null ? amount : amount * mod.damageMult(a);
      } catch (Throwable t) {
         return amount;
      }
   }

   public static boolean isProtected(Entity entity) {
      return entity instanceof AbstractVillager;
   }

   public static boolean notProtected(Entity entity) {
      return !(entity instanceof AbstractVillager);
   }

   public static void begin(TheringssmppluginMod mod, Entity victim, double amount, TheringssmppluginMod.Ability ability) {
      TheringssmppluginMod.Ability shown = ability;

      try {
         String name = null;
         if (hintFresh()) {
            TheringssmppluginMod.Ability hinted = lookup(hintKey);
            if (hinted != null && shown == null) {
               shown = hinted;
            }

            name = hinted != null ? displayName(hinted) : prettify(hintKey);
         }

         if (name == null && ability != null) {
            name = displayName(ability);
         }

         pendingName = name == null ? "a ring ability" : name;
         pendingVictim = victim.getUniqueId();
      } catch (Throwable t) {
         pendingVictim = null;
         pendingName = null;
      }

      RingFx.impact(mod, victim, amount, shown);
   }

   public static void end() {
      pendingVictim = null;
      pendingName = null;
   }

   public static void death(PlayerDeathEvent event) {
      try {
         Player dead = event.getEntity();
         if (pendingVictim != null && pendingName != null && pendingVictim.equals(dead.getUniqueId())) {
            event.deathMessage(Component.text(dead.getName() + " was killed by " + pendingName));
         }
      } catch (Throwable t) {
      }
   }

   private static String prettify(String key) {
      if (key == null) {
         return null;
      } else if (!key.equals(key.toUpperCase(Locale.ROOT))) {
         return key;
      } else {
         StringBuilder out = new StringBuilder();

         for (String part : key.toLowerCase(Locale.ROOT).split("_")) {
            if (!part.isEmpty()) {
               if (out.length() > 0) {
                  out.append(' ');
               }

               out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
         }

         return out.toString();
      }
   }

   private static String displayName(TheringssmppluginMod.Ability ability) {
      return ability.displayName.replace(" (Ultimate)", "").trim();
   }
}
