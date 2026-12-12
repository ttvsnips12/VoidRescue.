package net.mcreator.theringssmpplugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

public final class LevitationToggle {
   private static final double NORMAL_GRAVITY = 0.08;
   private static final Map<UUID, Boolean> CACHE = new HashMap<>();
   private static NamespacedKey key;

   private LevitationToggle() {
   }

   private static NamespacedKey key() {
      if (key == null) {
         key = new NamespacedKey(PsychicRing.mod, "psychic_levitation");
      }

      return key;
   }

   public static boolean enabled(Player var0) {
      UUID var1 = var0.getUniqueId();
      Boolean var2 = CACHE.get(var1);
      if (var2 != null) {
         return var2;
      } else {
         boolean var3 = true;

         try {
            Integer var4 = (Integer)var0.getPersistentDataContainer().getOrDefault(key(), PersistentDataType.INTEGER, 1);
            var3 = var4 == null || var4 != 0;
         } catch (Throwable var5) {
            var3 = true;
         }

         CACHE.put(var1, var3);
         return var3;
      }
   }

   static void set(Player var0, boolean var1) {
      CACHE.put(var0.getUniqueId(), var1);

      try {
         var0.getPersistentDataContainer().set(key(), PersistentDataType.INTEGER, var1 ? 1 : 0);
      } catch (Throwable var3) {
      }
   }

   public static void release(Player var0, PsychicRing.State var1) {
      try {
         if (!var1.hoverTouched) {
            return;
         }

         AttributeInstance var2 = var0.getAttribute(Attribute.GRAVITY);
         if (var2 == null) {
            return;
         }

         double var3 = var2.getBaseValue();
         if (Math.abs(var3 - var1.lastGravity) <= 1.0E-4 || Math.abs(var3 - 0.08) <= 1.0E-4) {
            PsychicRing.setGravity(var2, var1, 0.08);
         }

         var1.hoverTouched = false;
         var1.hasLastY = false;
         var1.vy = 0.0;
      } catch (Throwable var5) {
      }
   }

   private static void say(Player var0, String var1, NamedTextColor var2) {
      var0.sendMessage(Component.text(var1, var2));
   }

   public static boolean command(CommandSender var0, String[] var1) {
      if (!(var0 instanceof Player var2)) {
         var0.sendMessage(Component.text("Only players can toggle levitation.", NamedTextColor.RED));
         return true;
      } else if (!PsychicRing.owns(var2.getUniqueId())) {
         say(var2, "You need a Psychic Ring to levitate.", NamedTextColor.GRAY);
         return true;
      } else {
         boolean var3 = enabled(var2);
         String var4 = var1.length > 0 ? var1[0].toLowerCase(Locale.ROOT) : "toggle";
         boolean var5;
         switch (var4) {
            case "on":
            case "enable":
            case "true":
               var5 = true;
               break;
            case "off":
            case "disable":
            case "false":
               var5 = false;
               break;
            case "status":
            case "check":
               say(var2, "Levitation is " + (var3 ? "ON" : "OFF") + ". Use /levitation to switch it.", NamedTextColor.LIGHT_PURPLE);
               return true;
            case "toggle":
            case "switch":
               var5 = !var3;
               break;
            default:
               say(var2, "Use /levitation, /levitation on, /levitation off or /levitation status.", NamedTextColor.GRAY);
               return true;
         }

         set(var2, var5);
         say(
            var2,
            var5 ? "Levitation ON: you hover above the ground again." : "Levitation OFF: you stay on the ground.",
            var5 ? NamedTextColor.GREEN : NamedTextColor.GRAY
         );
         return true;
      }
   }
}
