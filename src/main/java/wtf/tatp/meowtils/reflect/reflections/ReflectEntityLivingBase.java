package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.entity.EntityLivingBase;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectEntityLivingBase {
   public static final ReflectEntityLivingBase INSTANCE = new ReflectEntityLivingBase();
   private final ReflectClass owner = new ReflectClass("net/minecraft/entity/EntityLivingBase", "net/minecraft/unmapped/C_74425583", "pr");
   private final ReflectField jumpTicks;

   public ReflectEntityLivingBase() {
      this.jumpTicks = this.owner.field("jumpTicks", "field_70773_bE", "f_72766308", "bn");
   }

   public int getJumpTicks(EntityLivingBase entity) {
      return this.jumpTicks.getInt(entity);
   }

   public void setJumpTicks(EntityLivingBase entity, int ticks) {
      this.jumpTicks.setInt(entity, ticks);
   }
}
