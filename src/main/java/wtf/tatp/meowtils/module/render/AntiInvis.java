package wtf.tatp.meowtils.module.render;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.RenderPlayerEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.module.meowtils.GUI;
import wtf.tatp.meowtils.util.TeamUtil;

public class AntiInvis extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public float opacity = 50.0F;
   private static final Set<EntityPlayer> INVISIBLE = Collections.newSetFromMap(new WeakHashMap());
   private static final Set<EntityPlayer> RENDERING = Collections.newSetFromMap(new WeakHashMap());

   public AntiInvis() {
      super("Anti-Invis", Module.Category.Render);
      this.tag(Module.ModuleTag.SAFE);
      this.tooltip("Renders invisible players semi-transparent instead.");
      this.addOpacity(new OpacityValue("Opacity", "opacity", this));
   }

   @EventTarget
   public void onRenderPlayer(RenderPlayerEvent event) {
      EntityPlayer player = event.getPlayer();
      float dividedOpacity = this.opacity / 100.0F;
      if (event.getStage() == RenderPlayerEvent.Stage.PRE) {
         if (!shouldBeTransparent(player)) {
            return;
         }

         if (player.isInvisible()) {
            player.setInvisible(false);
            INVISIBLE.add(player);
         }

         if (dividedOpacity < 1.0F) {
            GL11.glPushAttrib(16385);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, dividedOpacity);
            RENDERING.add(player);
         }
      }

      if (event.getStage() == RenderPlayerEvent.Stage.POST) {
         if (INVISIBLE.contains(player)) {
            player.setInvisible(true);
            INVISIBLE.remove(player);
         }

         if (RENDERING.remove(player)) {
            GL11.glPopAttrib();
         }
      }

   }

   private static boolean shouldBeTransparent(EntityPlayer player) {
      Minecraft mc = Minecraft.getMinecraft();
      if (((GUI)Module.get(GUI.class)).debugMode) {
         return true;
      } else {
         return player != mc.thePlayer && player.isInvisible() && !TeamUtil.isBot(player);
      }
   }
}
