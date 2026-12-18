package wtf.tatp.meowtils.module.render;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.RenderTickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.util.Render;
import wtf.tatp.meowtils.util.User32Util;

public class Animations extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean fakeAutoblock = true;
   @Config
   public String autoblockMode = "Always";
   @Config
   public boolean cancelSwing = false;
   @Config
   public boolean cancelSwingRightClick = false;
   @Config
   public boolean cancelConsume = false;
   @Config
   public boolean cancelBow = false;
   @Config
   public boolean blockAnimation = false;
   @Config
   public String blockAnimationMode = "Vanilla";
   private static long lastClickTime = 0L;
   private static boolean isKillaura = false;
   private static boolean blocked = false;

   public Animations() {
      super("Animations", Module.Category.Render);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Allows you to change certain animations. Visual only.\n§eNote: §eRightclick §eonly §eworks §eon §ewindows.");
      this.addExpand(new ExpandValue("Fake Autoblock", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "fakeAutoblock", this));
         e.addMode(new ModeValue("Activate", Arrays.asList("Always", "Rightclick", "Killaura"), "autoblockMode", this));
      }));
      this.addExpand(new ExpandValue("Block Animations", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "blockAnimation", this));
         e.addMode(new ModeValue("Mode", Arrays.asList("Vanilla", "Legacy", "Small", "Astolfo", "Exhibition", "Sigma", "Dortware", "Plain", "Soft", "Slight", "Sway", "Slide", "Nudge", "Lunge", "Down", "Dash"), "blockAnimationMode", this));
      }));
      this.addExpand(new ExpandValue("Cancel Animations", (e) -> {
         e.addToggle(new ToggleValue("Cancel swing animation", "cancelSwing", this));
         e.addCheck(new CheckValue("Rightclick only", "cancelSwingRightClick", this));
         e.addToggle(new ToggleValue("Cancel consume animation", "cancelConsume", this));
         e.addToggle(new ToggleValue("Cancel bow animation", "cancelBow", this));
      }));
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (this.autoblockMode.equals("Killaura")) {
            if (User32Util.holdingLeftClick() || User32Util.holdingRightClick()) {
               lastClickTime = System.currentTimeMillis();
            }

            long timeSinceClick = System.currentTimeMillis() - lastClickTime;
            isKillaura = this.mc.thePlayer.isSwingInProgress && !User32Util.holdingLeftClick() && !User32Util.holdingRightClick() && timeSinceClick > 500L;
         }
      }
   }

   @EventTarget
   public void onRenderTick(RenderTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == RenderTickEvent.Phase.PRE) {
         if (shouldBlock()) {
            Render.setBlocking(true);
            blocked = true;
         } else if (blocked && Render.isBlocking()) {
            Render.setBlocking(false);
            blocked = false;
         }

      }
   }

   private static boolean isSword(ItemStack item) {
      return item != null && item.getItem() instanceof ItemSword;
   }

   private static boolean shouldBlock() {
      Minecraft mc = Minecraft.getMinecraft();
      Animations a = (Animations)Module.get(Animations.class);
      if (!a.enabled) {
         return false;
      } else if (!a.fakeAutoblock) {
         return false;
      } else if (mc.thePlayer != null && mc.theWorld != null) {
         if (!isSword(mc.thePlayer.getHeldItem())) {
            return false;
         } else {
            String var2 = ((Animations)Module.get(Animations.class)).autoblockMode;
            byte var3 = -1;
            switch(var2.hashCode()) {
            case -539910687:
               if (var2.equals("Killaura")) {
                  var3 = 2;
               }
               break;
            case 609276172:
               if (var2.equals("Rightclick")) {
                  var3 = 1;
               }
               break;
            case 1964277295:
               if (var2.equals("Always")) {
                  var3 = 0;
               }
            }

            switch(var3) {
            case 0:
               return mc.thePlayer.isSwingInProgress;
            case 1:
               return User32Util.holdingRightClick();
            case 2:
               return isKillaura;
            default:
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static void vanillaTransform(float equip, float swing) {
      GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
      GlStateManager.translate(0.0F, equip * -0.6F, 0.0F);
      GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
      float f = MathHelper.sin(swing * swing * 3.1415927F);
      float f1 = MathHelper.sin(MathHelper.sqrt_float(swing) * 3.1415927F);
      GlStateManager.rotate(f * -20.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(f1 * -20.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(f1 * -80.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.scale(0.4F, 0.4F, 0.4F);
   }
}
