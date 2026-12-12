package net.mcreator.theringssmpplugin;

import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Cheap visuals that are not particle spam: block displays (one entity, animated on the client),
 * area effect clouds (one entity, the client draws the cloud), boss bar timers, titles and sounds.
 * Everything spawned here is non-persistent and removed on its own.
 */
final class LiteFx {
   static TheringssmppluginMod mod;
   private static final Map<String, LiteFx.Timer> TIMERS = new HashMap<>();
   private static boolean ticking;

   private LiteFx() {
   }

   static void install(TheringssmppluginMod plugin) {
      mod = plugin;
      if (!ticking) {
         ticking = true;
         Bukkit.getScheduler().runTaskTimer(plugin, LiteFx::tickTimers, 5L, 5L);
      }
   }

   private static void track(Entity e) {
      if (mod != null && e != null) {
         mod.fxEntities.add(e);
      }
   }

   private static void killLater(Entity e, long ticks) {
      Bukkit.getScheduler().runTaskLater(mod, () -> {
         if (mod != null) {
            mod.fxEntities.remove(e);
         }

         if (e.isValid()) {
            e.remove();
         }
      }, Math.max(1L, ticks));
   }

   private static BlockDisplay display(Location at, Material material, Vector3f translation, Quaternionf rotation, Vector3f scale, Color glow) {
      return at.getWorld().spawn(at, BlockDisplay.class, d -> {
         d.setBlock(material.createBlockData());
         d.setTransformation(new Transformation(translation, rotation, scale, new Quaternionf()));
         d.setBrightness(new Display.Brightness(15, 15));
         d.setPersistent(false);
         d.setShadowRadius(0.0F);
         d.setViewRange(1.5F);
         if (glow != null) {
            d.setGlowing(true);
            d.setGlowColorOverride(glow);
         }
      });
   }

   private static void animate(BlockDisplay d, long delay, int duration, Transformation to) {
      Bukkit.getScheduler().runTaskLater(mod, () -> {
         if (d.isValid()) {
            d.setInterpolationDelay(0);
            d.setInterpolationDuration(duration);
            d.setTransformation(to);
         }
      }, delay);
   }

   /** A cube that pops out of a point and shrinks away. */
   static void pop(Location at, Material material, float size, int ticks, Color glow) {
      if (at == null || at.getWorld() == null) {
         return;
      }

      float s0 = size * 0.2F;
      BlockDisplay d = display(at, material, new Vector3f(-s0 / 2.0F, -s0 / 2.0F, -s0 / 2.0F), new Quaternionf(), new Vector3f(s0, s0, s0), glow);
      track(d);
      Quaternionf spin = new Quaternionf().rotateXYZ(0.6F, 0.8F, 0.3F);
      animate(d, 2L, Math.max(1, ticks / 2), new Transformation(new Vector3f(-size / 2.0F, -size / 2.0F, -size / 2.0F), spin, new Vector3f(size, size, size), new Quaternionf()));
      Quaternionf spin2 = new Quaternionf().rotateXYZ(1.2F, 1.6F, 0.6F);
      animate(d, 2L + ticks / 2, Math.max(1, ticks / 2), new Transformation(new Vector3f(0.0F, 0.0F, 0.0F), spin2, new Vector3f(0.0F, 0.0F, 0.0F), new Quaternionf()));
      killLater(d, ticks + 4L);
   }

   /** A flat disc (two thin squares at 45 degrees) that sweeps out along the ground. */
   static void shockwave(Location center, Material material, float radius, int ticks) {
      if (center == null || center.getWorld() == null) {
         return;
      }

      Location at = center.clone();
      at.setYaw(0.0F);
      at.setPitch(0.0F);

      for (int i = 0; i < 2; i++) {
         Quaternionf rot = new Quaternionf().rotateY((float)(Math.PI / 4.0) * i);
         float r0 = 0.3F;
         BlockDisplay d = display(at, material, rotated(rot, -r0, 0.02F, -r0), rot, new Vector3f(r0 * 2.0F, 0.04F, r0 * 2.0F), null);
         track(d);
         animate(d, 2L, ticks, new Transformation(rotated(rot, -radius, 0.02F, -radius), rot, new Vector3f(radius * 2.0F, 0.04F, radius * 2.0F), new Quaternionf()));
         killLater(d, ticks + 3L);
      }
   }

   private static Vector3f rotated(Quaternionf rot, float x, float y, float z) {
      return rot.transform(new Vector3f(x, y, z));
   }

   /** A thin glowing beam from one point to another that fades out. */
   static void beam(Location from, Location to, Material material, float thickness, int ticks, Color glow) {
      if (from == null || to == null || from.getWorld() == null || from.getWorld() != to.getWorld()) {
         return;
      }

      Vector dir = to.toVector().subtract(from.toVector());
      float len = (float)dir.length();
      if (len < 0.05F) {
         return;
      }

      Vector3f d3 = new Vector3f((float)dir.getX(), (float)dir.getY(), (float)dir.getZ()).normalize();
      Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0.0F, 0.0F, 1.0F), d3);
      Location at = from.clone();
      at.setYaw(0.0F);
      at.setPitch(0.0F);
      BlockDisplay d = display(at, material, rotated(rot, -thickness / 2.0F, -thickness / 2.0F, 0.0F), rot, new Vector3f(thickness, thickness, len), glow);
      track(d);
      animate(d, 3L, Math.max(1, ticks - 3), new Transformation(rotated(rot, 0.0F, 0.0F, 0.0F), rot, new Vector3f(0.0F, 0.0F, len), new Quaternionf()));
      killLater(d, ticks + 2L);
   }

   /**
    * A block display that follows the player (offset from their feet) until it is removed.
    * It is moved with a smooth client-side teleport each tick instead of being a passenger,
    * so it never blocks other plugins from teleporting the player.
    */
   static BlockDisplay attach(Player player, Material material, float width, float height, float lift, Color glow, long ticks) {
      Location at = feet(player);
      BlockDisplay d = display(at, material, new Vector3f(-width / 2.0F, lift, -width / 2.0F), new Quaternionf(), new Vector3f(width, height, width), glow);
      d.setTeleportDuration(2);
      track(d);
      UUID owner = player.getUniqueId();
      Bukkit.getScheduler().runTaskTimer(mod, task -> {
         Player p = Bukkit.getPlayer(owner);
         if (!d.isValid() || p == null || p.isDead() || p.getWorld() != d.getWorld()) {
            task.cancel();
            if (d.isValid()) {
               d.remove();
            }
         } else {
            d.teleport(feet(p));
         }
      }, 1L, 1L);
      killLater(d, ticks);
      return d;
   }

   private static Location feet(Player player) {
      Location at = player.getLocation();
      at.setYaw(0.0F);
      at.setPitch(0.0F);
      return at;
   }

   /** A client-drawn cloud on the ground: one entity instead of hundreds of particles. */
   static void cloud(Location at, float radius, int ticks, Color color, float shrinkPerTick) {
      if (at == null || at.getWorld() == null) {
         return;
      }

      AreaEffectCloud c = at.getWorld().spawn(at, AreaEffectCloud.class, a -> {
         a.setRadius(radius);
         a.setDuration(ticks);
         a.setWaitTime(0);
         a.setRadiusPerTick(-Math.abs(shrinkPerTick));
         a.setRadiusOnUse(0.0F);
         a.setDurationOnUse(0);
         a.setReapplicationDelay(Integer.MAX_VALUE / 2);
         a.setParticle(Particle.DUST, new Particle.DustOptions(color, 1.6F));
         a.setPersistent(false);
      });
      track(c);
      killLater(c, ticks + 5L);
   }

   static void sound(Location at, Sound sound, float volume, float pitch) {
      if (at != null && at.getWorld() != null) {
         at.getWorld().playSound(at, sound, volume, pitch);
      }
   }

   static void particles(World w, Particle p, Location at, int count, double spread, double speed) {
      if (mod != null) {
         mod.emitParticle(w, p, at, count, spread, spread, spread, speed);
      }
   }

   static <T> void particles(World w, Particle p, Location at, int count, double spread, double speed, T data) {
      if (mod != null) {
         mod.emitParticle(w, p, at, count, spread, spread, spread, speed, data);
      }
   }

   static void title(Player player, String main, String sub, NamedTextColor color) {
      player.showTitle(
         Title.title(
            Component.text(main, color, new TextDecoration[]{TextDecoration.BOLD}),
            Component.text(sub, NamedTextColor.GRAY),
            Title.Times.times(Duration.ofMillis(150L), Duration.ofMillis(1200L), Duration.ofMillis(400L))
         )
      );
   }

   /** A boss bar countdown on the caster's screen while an ultimate is active. */
   static void timer(Player player, String key, String label, BossBar.Color color, long untilMs) {
      String id = player.getUniqueId() + ":" + key;
      LiteFx.Timer old = TIMERS.remove(id);
      if (old != null) {
         old.hide();
      }

      long now = System.currentTimeMillis();
      LiteFx.Timer t = new LiteFx.Timer(player.getUniqueId(), BossBar.bossBar(Component.text(label), 1.0F, color, BossBar.Overlay.PROGRESS), now, untilMs, label);
      player.showBossBar(t.bar);
      TIMERS.put(id, t);
   }

   static void stopTimer(Player player, String key) {
      LiteFx.Timer t = TIMERS.remove(player.getUniqueId() + ":" + key);
      if (t != null) {
         t.hide();
      }
   }

   private static void tickTimers() {
      long now = System.currentTimeMillis();
      Iterator<Entry<String, LiteFx.Timer>> it = TIMERS.entrySet().iterator();

      while (it.hasNext()) {
         LiteFx.Timer t = it.next().getValue();
         Player p = Bukkit.getPlayer(t.player);
         if (p == null || now >= t.until) {
            t.hide();
            it.remove();
         } else {
            float progress = (float)Math.max(0.0, Math.min(1.0, (double)(t.until - now) / Math.max(1L, t.until - t.start)));
            t.bar.progress(progress);
            t.bar.name(Component.text(t.label + "  " + (t.until - now + 999L) / 1000L + "s"));
         }
      }
   }

   static void clearAll() {
      for (LiteFx.Timer t : TIMERS.values()) {
         t.hide();
      }

      TIMERS.clear();
   }

   static final class Timer {
      final UUID player;
      final BossBar bar;
      final long start;
      final long until;
      final String label;

      Timer(UUID player, BossBar bar, long start, long until, String label) {
         this.player = player;
         this.bar = bar;
         this.start = start;
         this.until = until;
         this.label = label;
      }

      void hide() {
         Player p = Bukkit.getPlayer(this.player);
         if (p != null) {
            p.hideBossBar(this.bar);
         }
      }
   }
}
