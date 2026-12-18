package wtf.tatp.meowtils.asm.hooks;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.Invoke;
import wtf.tatp.meowtils.asm.api.Redirect;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.RenderWorldLastEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.advanced.GhostHand;
import wtf.tatp.meowtils.module.utility.Freelook;
import wtf.tatp.meowtils.module.utility.Tweaks;
import wtf.tatp.meowtils.module.utility.ViewClip;
import wtf.tatp.meowtils.reflect.reflections.ReflectEntityRenderer;

@HookTarget(
   normal = "net/minecraft/client/renderer/EntityRenderer",
   intermediary = "net/minecraft/unmapped/C_03140863",
   vanilla = "bfk"
)
public class HookEntityRenderer {
   private static float originalYaw;
   private static float originalPrevYaw;
   private static float originalPitch;
   private static float originalPrevPitch;
   private static float originalRenderYawOffset;
   private static float originalRotationYawHead;
   private static boolean postedOverlayThisFrame;

   @Inject(
      mcp = "updateCameraAndRender",
      srg = "func_181560_a",
      intermediary = "m_08357947",
      vanilla = "a",
      desNormal = "(FJ)V",
      desIntermediary = "(FJ)V",
      desVanilla = "(FJ)V",
      at = InjectPoint.HEAD
   )
   public static void updateCameraAndRender() {
      postedOverlayThisFrame = false;
   }

   @Invoke(
      mcp = "renderWorldPass",
      srg = "func_175068_a",
      intermediary = "m_63866511",
      vanilla = "a",
      desNormal = "(IFJ)V",
      desIntermediary = "(IFJ)V",
      desVanilla = "(IFJ)V",
      invokeOwnerNormal = "net/minecraft/client/renderer/GlStateManager",
      invokeOwnerIntermediary = "net/minecraft/unmapped/C_37925375",
      invokeOwnerVanilla = "bfl",
      invokeMcp = "disableFog",
      invokeSrg = "func_179106_n",
      invokeIntermediary = "m_31619385",
      invokeVanilla = "n",
      invokeDesNormal = "()V",
      invokeDesIntermediary = "()V",
      invokeDesVanilla = "()V",
      passArgs = true,
      shift = InvokeShift.AFTER
   )
   public static void renderWorldPassInvoke(int pass, float partialTicks, long finishTimeNano) {
      RenderWorldLastEvent event = new RenderWorldLastEvent(partialTicks);
      EventManager.post(event);
   }

   @Inject(
      mcp = "setupOverlayRendering",
      srg = "func_78478_c",
      intermediary = "m_21822970",
      vanilla = "j",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.RETURN
   )
   public static void setupOverlayRendering() {
      if (!postedOverlayThisFrame) {
         postedOverlayThisFrame = true;
         RenderGameOverlayEvent event = new RenderGameOverlayEvent();
         EventManager.post(event);
      }
   }

   @Inject(
      mcp = "orientCamera",
      srg = "func_78467_g",
      intermediary = "m_30033001",
      vanilla = "f",
      desNormal = "(F)V",
      desIntermediary = "(F)V",
      desVanilla = "(F)V",
      at = InjectPoint.HEAD
   )
   public static void orientCameraHead() {
      if (Freelook.isActive()) {
         Entity entity = Minecraft.getMinecraft().getRenderViewEntity();
         if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)entity;
            originalYaw = entity.rotationYaw;
            originalPrevYaw = entity.prevRotationYaw;
            originalPitch = entity.rotationPitch;
            originalPrevPitch = entity.prevRotationPitch;
            originalRenderYawOffset = living.renderYawOffset;
            originalRotationYawHead = living.rotationYawHead;
            entity.rotationYaw = Freelook.getYaw();
            entity.prevRotationYaw = Freelook.getYaw();
            entity.rotationPitch = Freelook.getPitch();
            entity.prevRotationPitch = Freelook.getPitch();
            living.renderYawOffset = Freelook.getYaw();
            living.rotationYawHead = Freelook.getYaw();
         }
      }

   }

   @Inject(
      mcp = "orientCamera",
      srg = "func_78467_g",
      intermediary = "m_30033001",
      vanilla = "f",
      desNormal = "(F)V",
      desIntermediary = "(F)V",
      desVanilla = "(F)V",
      at = InjectPoint.RETURN
   )
   public static void orientCameraReturn() {
      if (Freelook.isActive()) {
         Entity entity = Minecraft.getMinecraft().getRenderViewEntity();
         if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)entity;
            entity.rotationYaw = originalYaw;
            entity.prevRotationYaw = originalPrevYaw;
            entity.rotationPitch = originalPitch;
            entity.prevRotationPitch = originalPrevPitch;
            living.renderYawOffset = originalRenderYawOffset;
            living.rotationYawHead = originalRotationYawHead;
         }
      }

   }

   @Redirect(
      mcp = "orientCamera",
      srg = "func_78467_g",
      intermediary = "m_30033001",
      vanilla = "f",
      desNormal = "(F)V",
      desIntermediary = "(F)V",
      desVanilla = "(F)V",
      targetOwnerNormal = "net/minecraft/util/Vec3",
      targetOwnerIntermediary = "net/minecraft/unmapped/C_94584382",
      targetOwnerVanilla = "aui",
      targetMcp = "distanceTo",
      targetSrg = "func_72438_d",
      targetIntermediary = "m_74339345",
      targetVanilla = "f",
      targetDesNormal = "(Lnet/minecraft/util/Vec3;)D",
      targetDesIntermediary = "(Lnet/minecraft/unmapped/C_94584382;)D",
      targetDesVanilla = "(Laui;)D"
   )
   public static double distanceTo(Object hitVec, Object cameraPos) {
      Vec3 hitVecCast = (Vec3)hitVec;
      Vec3 cameraPosCast = (Vec3)cameraPos;
      return ((ViewClip)Module.get(ViewClip.class)).enabled ? (double)ReflectEntityRenderer.INSTANCE.getThirdPersonDistanceTemp(Minecraft.getMinecraft()) : hitVecCast.distanceTo(cameraPosCast);
   }

   @Redirect(
      mcp = "getMouseOver",
      srg = "func_78473_a",
      intermediary = "m_09175101",
      vanilla = "a",
      desNormal = "(F)V",
      desIntermediary = "(F)V",
      desVanilla = "(F)V",
      targetOwnerNormal = "java/util/List",
      targetOwnerIntermediary = "java/util/List",
      targetOwnerVanilla = "java/util/List",
      targetMcp = "size",
      targetSrg = "size",
      targetIntermediary = "size",
      targetVanilla = "size",
      targetDesNormal = "()I",
      targetDesIntermediary = "()I",
      targetDesVanilla = "()I"
   )
   public static int getMouseOver(List<Object> entityList) {
      GhostHand g = (GhostHand)Module.get(GhostHand.class);
      if (g.enabled) {
         entityList.removeIf(g::shouldActivate);
      }

      return entityList.size();
   }

   @Inject(
      mcp = "getFOVModifier",
      srg = "func_78481_a",
      intermediary = "m_68068742",
      vanilla = "a",
      desNormal = "(FZ)F",
      desIntermediary = "(FZ)F",
      desVanilla = "(FZ)F",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void setupCameraTransform(float partialTicks, boolean useFovSetting, CallbackInfoReturnable cir) {
      Tweaks t = (Tweaks)Module.get(Tweaks.class);
      if (useFovSetting && t.enabled && t.disableDynamicFov) {
         cir.setReturnValue(Minecraft.getMinecraft().gameSettings.fovSetting);
      }

   }

   @Inject(
      mcp = "hurtCameraEffect",
      srg = "func_78482_e",
      intermediary = "m_51533744",
      vanilla = "d",
      desNormal = "(F)V",
      desIntermediary = "(F)V",
      desVanilla = "(F)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void hurtCameraEffect(float partialTicks, CallbackInfo ci) {
      Tweaks t = (Tweaks)Module.get(Tweaks.class);
      if (t.enabled && t.noHurtCam) {
         ci.setCancelled(true);
      }

   }
}
