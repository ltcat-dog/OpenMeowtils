package wtf.tatp.meowtils.module.render;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.RenderWorldLastEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.util.TeamUtil;

public class HealthESP extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean showSelf = false;
   private static String espMode = "Raven";

   public HealthESP() {
      super("HealthESP", Module.Category.Render);
      this.tag(Module.ModuleTag.SAFE);
      this.tooltip("Renders a health bar on players.");
      this.addToggle(new ToggleValue("Show self", "showSelf", this));
   }

   @EventTarget
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         Iterator var2 = this.mc.theWorld.playerEntities.iterator();

         while(true) {
            EntityPlayer player;
            do {
               do {
                  do {
                     if (!var2.hasNext()) {
                        return;
                     }

                     player = (EntityPlayer)var2.next();
                  } while(TeamUtil.isBot(player));
               } while(!this.showSelf && player == this.mc.thePlayer);
            } while(this.showSelf && player == this.mc.thePlayer && this.mc.gameSettings.thirdPersonView == 0);

            if (player.deathTime == 0) {
               this.renderHealthBar(player, event);
            }
         }
      }
   }

   private void renderHealthBar(EntityPlayer player, RenderWorldLastEvent event) {
      double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * (double)event.getPartialTicks() - this.mc.getRenderManager().viewerPosX;
      double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * (double)event.getPartialTicks() - this.mc.getRenderManager().viewerPosY;
      double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * (double)event.getPartialTicks() - this.mc.getRenderManager().viewerPosZ;
      double healthRatio = (double)(player.getHealth() / player.getMaxHealth());
      int barHeight = (int)(74.0D * healthRatio);
      barHeight = Math.max(0, Math.min(barHeight, 74));
      int ravenBarColor = healthRatio < 0.3D ? Color.red.getRGB() : (healthRatio < 0.5D ? Color.orange.getRGB() : (healthRatio < 0.7D ? Color.yellow.getRGB() : Color.green.getRGB()));
      if (espMode.equals("Raven")) {
         boolean depthEnabled = GL11.glIsEnabled(2929);
         GlStateManager.pushMatrix();
         GlStateManager.translate(x, y - 0.2D, z);
         GlStateManager.rotate(-this.mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
         GlStateManager.disableDepth();
         GlStateManager.scale(0.03F, 0.03F, 0.03F);
         Gui.drawRect(21, -1, 25, 75, Color.black.getRGB());
         Gui.drawRect(22, barHeight, 24, 74, Color.darkGray.getRGB());
         Gui.drawRect(22, 0, 24, barHeight, ravenBarColor);
         if (depthEnabled) {
            GlStateManager.enableDepth();
         } else {
            GlStateManager.disableDepth();
         }

         GlStateManager.popMatrix();
      }

   }
}
