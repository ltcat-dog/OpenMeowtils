package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.render.Animations;
import wtf.tatp.meowtils.util.Render;

@HookTarget(
   normal = "net/minecraft/client/renderer/ItemRenderer",
   intermediary = "net/minecraft/unmapped/C_35412243",
   vanilla = "bfn"
)
public class HookItemRenderer {
   private static float partialTicks;

   @Inject(
      mcp = "renderItemInFirstPerson",
      srg = "func_78440_a",
      intermediary = "m_03415899",
      vanilla = "a",
      desNormal = "(F)V",
      desIntermediary = "(F)V",
      desVanilla = "(F)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void renderItemInFirstPerson(float pt) {
      partialTicks = pt;
   }

   @Inject(
      mcp = "transformFirstPersonItem",
      srg = "func_178096_b",
      intermediary = "m_07123217",
      vanilla = "b",
      desNormal = "(FF)V",
      desIntermediary = "(FF)V",
      desVanilla = "(FF)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void transformFirstPersonItem(float equip, float swing, CallbackInfo ci) {
      Animations a = (Animations)Module.get(Animations.class);
      if (a.enabled) {
         if (a.blockAnimation) {
            EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
            if (player != null && (player.isBlocking() || Render.isBlocking())) {
               float swingProgress = player.getSwingProgress(partialTicks);
               float swingProgressSqrt = MathHelper.sqrt_float(swingProgress);
               float sine = MathHelper.sin(swingProgressSqrt * 3.1415927F);
               String var8 = a.blockAnimationMode;
               byte var9 = -1;
               switch(var8.hashCode()) {
               case -2022711319:
                  if (var8.equals("Legacy")) {
                     var9 = 1;
                  }
                  break;
               case -1815777117:
                  if (var8.equals("Slight")) {
                     var9 = 9;
                  }
                  break;
               case -352259601:
                  if (var8.equals("Exhibition")) {
                     var9 = 4;
                  }
                  break;
               case 2122674:
                  if (var8.equals("Dash")) {
                     var9 = 15;
                  }
                  break;
               case 2136258:
                  if (var8.equals("Down")) {
                     var9 = 14;
                  }
                  break;
               case 2582602:
                  if (var8.equals("Soft")) {
                     var9 = 8;
                  }
                  break;
               case 2590140:
                  if (var8.equals("Sway")) {
                     var9 = 10;
                  }
                  break;
               case 73782147:
                  if (var8.equals("Lunge")) {
                     var9 = 13;
                  }
                  break;
               case 75619579:
                  if (var8.equals("Nudge")) {
                     var9 = 12;
                  }
                  break;
               case 77195690:
                  if (var8.equals("Plain")) {
                     var9 = 7;
                  }
                  break;
               case 79882757:
                  if (var8.equals("Sigma")) {
                     var9 = 5;
                  }
                  break;
               case 79973777:
                  if (var8.equals("Slide")) {
                     var9 = 11;
                  }
                  break;
               case 79996135:
                  if (var8.equals("Small")) {
                     var9 = 2;
                  }
                  break;
               case 961091784:
                  if (var8.equals("Astolfo")) {
                     var9 = 3;
                  }
                  break;
               case 1355172906:
                  if (var8.equals("Dortware")) {
                     var9 = 6;
                  }
                  break;
               case 1897755483:
                  if (var8.equals("Vanilla")) {
                     var9 = 0;
                  }
               }

               switch(var9) {
               case 0:
                  Animations.vanillaTransform(equip, swingProgress);
                  break;
               case 1:
                  GlStateManager.translate(0.0F, 0.05F, -0.1F);
                  Animations.vanillaTransform(equip, swingProgress);
                  break;
               case 2:
                  GlStateManager.translate(0.08F, -0.027F, -0.33F);
                  Animations.vanillaTransform(equip, swingProgress);
                  break;
               case 3:
                  float astolfoSine = MathHelper.sin(swingProgressSqrt * 3.1F);
                  float astolfoSwingSine = MathHelper.sin(swingProgress * swingProgress * 3.1415927F);
                  Animations.vanillaTransform(equip, 0.0F);
                  GlStateManager.rotate(astolfoSwingSine * -20.0F, 0.0F, 1.0F, 0.0F);
                  GlStateManager.rotate(-sine, 0.0F, 0.0F, 1.0F);
                  GlStateManager.rotate(sine * -45.0F, 1.0F, 0.0F, 0.0F);
                  GlStateManager.rotate(-sine * 25.0F, -8.0F, -0.2F, 9.0F);
                  GlStateManager.rotate(-astolfoSine * 30.0F, 1.0F, astolfoSine / 2.0F, 0.0F);
                  break;
               case 4:
                  GlStateManager.translate(0.0F, -0.1F, 0.0F);
                  Animations.vanillaTransform(equip / 2.0F, 0.0F);
                  GlStateManager.translate(0.1F, 0.4F, -0.1F);
                  GlStateManager.rotate(-sine * 30.0F, sine / 2.0F, 0.0F, 9.0F);
                  GlStateManager.rotate(-sine * 50.0F, 0.8F, sine / 2.0F, 0.0F);
                  break;
               case 5:
                  Animations.vanillaTransform(equip * 0.5F, 0.0F);
                  GlStateManager.rotate(-sine * 27.5F, -8.0F, 0.0F, 9.0F);
                  GlStateManager.rotate(-sine * 45.0F, 1.0F, sine / 2.0F, 0.0F);
                  GlStateManager.translate(-0.1F, 0.3F, 0.1F);
                  break;
               case 6:
                  float dortwareSine = MathHelper.sin(swingProgressSqrt * 3.1415927F - 3.0F);
                  Animations.vanillaTransform(equip, 0.0F);
                  GlStateManager.rotate(-sine * 10.0F, 0.0F, 15.0F, 200.0F);
                  GlStateManager.rotate(-sine * 10.0F, 300.0F, sine / 2.0F, 1.0F);
                  GlStateManager.translate(3.4F, 0.3F, -0.4F);
                  GlStateManager.translate(-2.1F, -0.2F, 0.1F);
                  GlStateManager.rotate(dortwareSine * 13.0F, -10.0F, -1.4F, -10.0F);
                  break;
               case 7:
                  float plainSine = MathHelper.sin(MathHelper.sqrt_float(swingProgress) * 3.1F);
                  GlStateManager.translate(0.0F, 0.125F, -0.1F);
                  Animations.vanillaTransform(equip / 3.0F, 0.0F);
                  GlStateManager.rotate(-plainSine * 16.666666F, plainSine / 3.0F, -2.4F, 5.0F);
                  GlStateManager.rotate(-plainSine * 75.0F, 1.5F, plainSine / 3.0F, 0.0F);
                  GlStateManager.rotate(plainSine * 32.22222F, plainSine / 3.0F, -2.7F, 5.0F);
                  break;
               case 8:
                  float softSine = MathHelper.sin(swingProgress * swingProgress * 3.1415927F);
                  GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
                  GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
                  GlStateManager.rotate(softSine * -20.0F, 0.0F, 1.0F, 0.0F);
                  GlStateManager.rotate(sine * -20.0F, 0.0F, 0.0F, 1.0F);
                  GlStateManager.rotate(sine * -40.0F, 1.0F, 0.0F, 0.0F);
                  GlStateManager.scale(0.4F, 0.4F, 0.4F);
                  break;
               case 9:
                  Animations.vanillaTransform(equip / 2.0F, 0.0F);
                  GlStateManager.rotate(-sine * 20.0F, sine / 2.0F, 0.0F, 9.0F);
                  GlStateManager.rotate(-sine * 30.0F, 1.0F, sine / 2.0F, 0.0F);
                  break;
               case 10:
                  float t = (float)(System.currentTimeMillis() % 1200L) / 1200.0F * 6.2831855F;
                  GlStateManager.translate(0.0F, 0.07F, 0.0F);
                  GlStateManager.rotate(MathHelper.sin(t) * 5.0F, 0.0F, 0.0F, 1.0F);
                  Animations.vanillaTransform(equip, 0.0F);
                  GlStateManager.rotate(-sine * 40.0F, 1.0F, 0.0F, 0.0F);
                  break;
               case 11:
                  float slideSine = MathHelper.sin(swingProgressSqrt * 2.9415927F);
                  GlStateManager.translate(-0.1F, 0.15F, 0.0F);
                  Animations.vanillaTransform(0.0F, 0.0F);
                  GlStateManager.translate(-0.05F, 0.0F, 0.35F);
                  GlStateManager.rotate(-slideSine * 30.0F, -15.0F, slideSine, 10.0F);
                  GlStateManager.rotate(-slideSine * 70.0F, 5.0F, -slideSine, 0.0F);
                  GlStateManager.scale(0.75F, 0.75F, 0.75F);
                  break;
               case 12:
                  float nudgeSine1 = MathHelper.sin(swingProgressSqrt * 3.0F);
                  float nudgeSine2 = MathHelper.sin(swingProgressSqrt * 4.9415927F);
                  GlStateManager.translate(-0.1F, 0.09F, 0.0F);
                  Animations.vanillaTransform(0.0F, 1.0F);
                  GlStateManager.rotate(-nudgeSine1 * 60.0F, -90.0F, -nudgeSine2, 10.0F);
                  GlStateManager.rotate(-nudgeSine1 * 110.0F, 15.0F, nudgeSine2, 0.0F);
                  break;
               case 13:
                  GlStateManager.translate(0.0F, 0.0F, -sine * 0.3F);
                  Animations.vanillaTransform(equip, 0.0F);
                  GlStateManager.rotate(-sine * 15.0F, 1.0F, 0.0F, 0.0F);
                  break;
               case 14:
                  GlStateManager.translate(0.0F, 0.15F, 0.0F);
                  Animations.vanillaTransform(0.1F, 0.0F);
                  GlStateManager.translate(-0.634F, 0.32F, -0.133F);
                  GlStateManager.rotate(-sine * 40.0F, 4.278F, 11.255F, -0.179F);
                  GlStateManager.rotate(-sine * 80.0F, 0.555F, -0.922F, -0.039F);
                  GlStateManager.translate(0.5F, -0.2F, 0.0F);
                  break;
               case 15:
                  Animations.vanillaTransform(equip / 2.0F, 0.0F);
                  GlStateManager.rotate(-sine * 30.0F, 9.0F, -0.2F, 9.0F);
                  GlStateManager.rotate(-sine * 22.5F, sine, 0.0F, 9.0F);
                  GlStateManager.rotate(-sine * 30.0F, sine, sine / 2.0F, 0.0F);
                  break;
               default:
                  return;
               }

               ci.setCancelled(true);
            }
         }
      }
   }
}
