package wtf.tatp.meowtils.module.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemSnowball;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.RenderWorldLastEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.Render;

public class Trajectories extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int red = 255;
   @Config
   public int green = 255;
   @Config
   public int blue = 255;
   @Config
   public String mode = "Outline";
   @Config
   public boolean highlightTarget = true;
   @Config
   public boolean recolorEntity = true;
   @Config
   public boolean expandFireballHit = true;
   @Config
   public boolean forEggs = true;
   @Config
   public boolean forSnowballs = true;
   @Config
   public boolean forPearls = true;
   @Config
   public boolean forFireballs = true;
   @Config
   public boolean forBows = true;

   public Trajectories() {
      super("Trajectories", Module.Category.Render);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Shows the trajectory for projectiles you can throw.");
      ColorLink colorLink = new ColorLink("red", "green", "blue", this);
      this.addColor(new ColorValue("Color", colorLink));
      this.addSaturation(new SaturationValue(colorLink));
      this.addBrightness(new BrightnessValue(colorLink));
      this.addMode(new ModeValue("Mode", Arrays.asList("Outline", "Full"), "mode", this));
      this.addToggle(new ToggleValue("Highlight target", "highlightTarget", this));
      this.addToggle(new ToggleValue("Recolor target entity", "recolorEntity", this));
      this.addToggle(new ToggleValue("Expand fireball hit", "expandFireballHit", this));
      this.addCheck(new CheckValue("For §eEggs", "forEggs", this));
      this.addCheck(new CheckValue("For §bSnowballs", "forSnowballs", this));
      this.addCheck(new CheckValue("For §5Pearls", "forPearls", this));
      this.addCheck(new CheckValue("For §cFireballs", "forFireballs", this));
      this.addCheck(new CheckValue("For §6Bows", "forBows", this));
   }

   @EventTarget
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (this.mc.thePlayer.getHeldItem() != null) {
            Item item = this.mc.thePlayer.getHeldItem().getItem();
            boolean fullMode = this.mode.equals("Full");
            boolean isFireball = false;
            double velocity;
            double gravity;
            float charge;
            if (this.forBows && item instanceof ItemBow) {
               if (!this.mc.thePlayer.isUsingItem()) {
                  return;
               }

               charge = (float)this.mc.thePlayer.getItemInUseDuration() / 20.0F;
               charge = (charge * charge + charge * 2.0F) / 3.0F;
               if (charge < 0.1F) {
                  return;
               }

               velocity = (double)(Math.min(charge, 1.0F) * 3.0F);
               gravity = 0.05D;
            } else if ((!this.forPearls || !(item instanceof ItemEnderPearl)) && (!this.forSnowballs || !(item instanceof ItemSnowball)) && (!this.forEggs || !(item instanceof ItemEgg))) {
               if (!this.forFireballs || !(item instanceof ItemFireball)) {
                  return;
               }

               velocity = 1.0D;
               gravity = 0.0D;
               isFireball = true;
            } else {
               velocity = 1.5D;
               gravity = 0.03D;
            }

            charge = event.getPartialTicks();
            float yaw = this.mc.thePlayer.rotationYaw;
            float pitch = this.mc.thePlayer.rotationPitch;
            double renderX = this.mc.thePlayer.lastTickPosX + (this.mc.thePlayer.posX - this.mc.thePlayer.lastTickPosX) * (double)charge;
            double renderY = this.mc.thePlayer.lastTickPosY + (this.mc.thePlayer.posY - this.mc.thePlayer.lastTickPosY) * (double)charge;
            double renderZ = this.mc.thePlayer.lastTickPosZ + (this.mc.thePlayer.posZ - this.mc.thePlayer.lastTickPosZ) * (double)charge;
            double eyeY = renderY + (double)this.mc.thePlayer.getEyeHeight();
            double x = renderX - (double)MathHelper.cos(yaw / 180.0F * 3.1415927F) * 0.16D;
            double y = eyeY - 0.1D;
            double z = renderZ - (double)MathHelper.sin(yaw / 180.0F * 3.1415927F) * 0.16D;
            double x2 = (double)(-MathHelper.sin(yaw / 180.0F * 3.1415927F) * MathHelper.cos(pitch / 180.0F * 3.1415927F)) * velocity;
            double y2 = (double)(-MathHelper.sin(pitch / 180.0F * 3.1415927F)) * velocity;
            double z2 = (double)(MathHelper.cos(yaw / 180.0F * 3.1415927F) * MathHelper.cos(pitch / 180.0F * 3.1415927F)) * velocity;
            ArrayList<Vec3> lines = new ArrayList();
            lines.add(new Vec3(x - renderX, y - renderY, z - renderZ));
            MovingObjectPosition targetedBlock = null;
            Entity targetedEntity = null;
            int var35 = 0;

            while(y > 0.0D && var35++ < 200) {
               Vec3 start = new Vec3(x, y, z);
               Vec3 end = new Vec3(x + x2, y + y2, z + z2);
               MovingObjectPosition objectPosition = this.mc.theWorld.rayTraceBlocks(start, end, false, true, false);
               double blockDistance = objectPosition != null ? start.distanceTo(objectPosition.hitVec) : Double.MAX_VALUE;
               AxisAlignedBB axisAlignedBB = new AxisAlignedBB(x, y, z, x + x2, y + y2, z + z2);
               Entity closestEntity = null;
               Vec3 closestEntityHit = null;
               double entityDistance = Double.MAX_VALUE;
               Iterator var46 = this.mc.theWorld.getEntitiesWithinAABBExcludingEntity(this.mc.thePlayer, axisAlignedBB).iterator();

               while(var46.hasNext()) {
                  Entity entity = (Entity)var46.next();
                  if (entity.canBeCollidedWith()) {
                     AxisAlignedBB entityBox = entity.getEntityBoundingBox();
                     MovingObjectPosition movingObjectPosition = entityBox.calculateIntercept(start, end);
                     if (movingObjectPosition != null) {
                        double distance = start.distanceTo(movingObjectPosition.hitVec);
                        if (distance < entityDistance) {
                           entityDistance = distance;
                           closestEntity = entity;
                           closestEntityHit = movingObjectPosition.hitVec;
                        }
                     }
                  }
               }

               if (objectPosition != null || closestEntity != null) {
                  Vec3 hitVec;
                  if (entityDistance < blockDistance) {
                     targetedEntity = closestEntity;
                     hitVec = closestEntityHit;
                  } else {
                     targetedBlock = objectPosition;
                     hitVec = objectPosition.hitVec;
                  }

                  lines.add(new Vec3(hitVec.xCoord - renderX, hitVec.yCoord - renderY, hitVec.zCoord - renderZ));
                  break;
               }

               x += x2;
               y += y2;
               z += z2;
               x2 *= 0.99D;
               y2 *= 0.99D;
               z2 *= 0.99D;
               y2 -= gravity;
               lines.add(new Vec3(x - renderX, y - renderY, z - renderZ));
            }

            this.render(lines);
            if (this.highlightTarget) {
               float entityExpand = 0.0F;
               float blockExpand = 0.0F;
               if (targetedEntity != null) {
                  if (targetedEntity instanceof EntityPlayer) {
                     entityExpand = 0.1F;
                  }

                  Render.drawEntityBox(targetedEntity, true, fullMode, this.getEntityColor(), !fullMode, this.getEntityColor(), (double)entityExpand, (double)entityExpand, (double)entityExpand, false);
               } else if (targetedBlock != null) {
                  BlockPos pos = targetedBlock.getBlockPos();
                  if (this.expandFireballHit && isFireball) {
                     blockExpand = 0.8F;
                  }

                  AxisAlignedBB box = this.mc.theWorld.getBlockState(pos).getBlock().getSelectedBoundingBox(this.mc.theWorld, pos);
                  if (box == null) {
                     box = new AxisAlignedBB((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)(pos.getX() + 1), (double)(pos.getY() + 1), (double)(pos.getZ() + 1));
                  }

                  Render.drawBlockBox(box, pos, fullMode, this.getColor(), !fullMode, this.getColor(), (double)blockExpand, (double)blockExpand, (double)blockExpand);
               }
            }

         }
      }
   }

   private void render(ArrayList<Vec3> lines) {
      GlStateManager.pushMatrix();
      GlStateManager.disableTexture2D();
      GlStateManager.depthMask(false);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color((float)this.red / 255.0F, (float)this.green / 255.0F, (float)this.blue / 255.0F);
      GL11.glLineWidth(1.5F);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
      wr.begin(3, DefaultVertexFormats.POSITION);
      Iterator var3 = lines.iterator();

      while(var3.hasNext()) {
         Vec3 p = (Vec3)var3.next();
         wr.pos(p.xCoord, p.yCoord, p.zCoord).endVertex();
      }

      Tessellator.getInstance().draw();
      GL11.glDisable(2848);
      GL11.glLineWidth(2.0F);
      GlStateManager.depthMask(true);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableBlend();
      GlStateManager.enableTexture2D();
      GlStateManager.popMatrix();
   }

   private Color getColor() {
      return this.mode.equals("Full") ? ColorUtil.getColor(this.red, this.green, this.blue, 100) : ColorUtil.getColor(this.red, this.green, this.blue);
   }

   private Color getEntityColor() {
      if (!this.recolorEntity) {
         return this.getColor();
      } else {
         Color full = ColorUtil.getColor(85, 255, 85, 60);
         Color outline = ColorUtil.getColor(85, 255, 85);
         return this.mode.equals("Full") ? full : outline;
      }
   }
}
