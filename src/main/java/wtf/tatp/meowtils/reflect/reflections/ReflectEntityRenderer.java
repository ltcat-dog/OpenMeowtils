package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;
import wtf.tatp.meowtils.reflect.api.ReflectMethod;

public final class ReflectEntityRenderer {
   public static final ReflectEntityRenderer INSTANCE = new ReflectEntityRenderer();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/renderer/EntityRenderer", "net/minecraft/unmapped/C_03140863", "bfk");
   private final ReflectMethod loadShader;
   private final ReflectField thirdPersonDistanceTemp;

   public ReflectEntityRenderer() {
      this.loadShader = this.owner.method("loadShader", "func_175069_a", "m_86927847", "a", "(Lnet/minecraft/util/ResourceLocation;)V", "(Lnet/minecraft/unmapped/C_22168528;)V", "(Ljy;)V");
      this.thirdPersonDistanceTemp = this.owner.field("thirdPersonDistanceTemp", "field_78491_C", "f_37818763", "r");
   }

   public void loadShader(EntityRenderer entityRenderer, ResourceLocation resourceLocation) {
      this.loadShader.invokeVoid(entityRenderer, resourceLocation);
   }

   public float getThirdPersonDistanceTemp(Minecraft mc) {
      return this.thirdPersonDistanceTemp.getFloat(mc.entityRenderer);
   }
}
