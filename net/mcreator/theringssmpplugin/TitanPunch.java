package net.mcreator.theringssmpplugin;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class TitanPunch {
   private TitanPunch() {
   }

   public static boolean cast(TheringssmppluginMod var0, Player var1) {
      double var2 = var0.param(TheringssmppluginMod.Ability.PROTEIN_SHAKE, "range", 5.0);
      LivingEntity var4 = var0.targetInSight(var1, var2);
      if (var4 == null) {
         var0.msg(var1, "Nothing in reach to punch (" + Math.round(var2) + " blocks)", NamedTextColor.RED);
         return false;
      } else {
         World var5 = var4.getWorld();
         Vector var6 = var1.getEyeLocation().getDirection();
         Vector var7 = new Vector(var6.getX(), 0.0, var6.getZ());
         if (var7.getX() == 0.0 && var7.getZ() == 0.0) {
            var7 = new Vector(0.0, 0.0, 1.0);
         }

         var7.normalize().multiply(1.7);
         var7.setY(0.55);
         RingDamage.hint("Titan Punch");
         var0.abilityDamage(var1, var4, 10.0, TheringssmppluginMod.Ability.PROTEIN_SHAKE);
         var4.setVelocity(var7);
         Location var8 = var4.getLocation().add(0.0, Math.max(0.6, var4.getHeight() * 0.6), 0.0);
         var0.emitParticle(var5, Particle.EXPLOSION, var8, 1, 0.0, 0.0, 0.0, 0.0);
         var0.emitParticle(var5, Particle.CRIT, var8, 24, 0.4, 0.4, 0.4, 0.5);
         var0.emitParticle(var5, Particle.SWEEP_ATTACK, var8, 1, 0.0, 0.0, 0.0, 0.0);

         for (int var9 = 0; var9 < 16; var9++) {
            double var10 = (Math.PI * 2) * var9 / 16.0;
            var0.emitParticle(
               var5,
               Particle.POOF,
               var4.getLocation().add(Math.cos(var10) * 1.2, 0.2, Math.sin(var10) * 1.2),
               0,
               Math.cos(var10) * 0.25,
               0.05,
               Math.sin(var10) * 0.25,
               1.0
            );
         }

         var5.playSound(var8, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.3F, 0.7F);
         var5.playSound(var8, Sound.ENTITY_GENERIC_EXPLODE, 0.6F, 1.4F);
         var0.msg(var1, "Titan Punch!", NamedTextColor.RED);
         return true;
      }
   }
}
