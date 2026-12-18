package wtf.tatp.meowtils.util.anticheat.checks;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.antisnipe.AntiCheat;

public class NoSlowCheck {
   private int noSlowTicks = 0;

   public void anticheatCheck(EntityPlayer player) {
      if (((AntiCheat)Module.get(AntiCheat.class)).noSlow) {
         double deltaX = player.posX;
         double deltaZ = player.posZ;
         double speed = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
         if (player.isSprinting() && player.isUsingItem() && !player.isRiding()) {
            PotionEffect speedEffect = player.getActivePotionEffect(Potion.moveSpeed);
            double baseThreshold = 0.05D;
            if (speedEffect != null) {
               int amplifier = speedEffect.getAmplifier();
               baseThreshold *= 1.0D + 0.2D * (double)(amplifier + 1);
            }

            if (speed > baseThreshold) {
               ++this.noSlowTicks;
            } else {
               this.noSlowTicks = 0;
            }
         } else {
            this.noSlowTicks = 0;
         }

      }
   }

   public boolean failedNoSlow() {
      return this.noSlowTicks > 20;
   }

   public void reset() {
      this.noSlowTicks = 0;
   }
}
