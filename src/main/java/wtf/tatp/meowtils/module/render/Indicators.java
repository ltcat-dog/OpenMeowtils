package wtf.tatp.meowtils.module.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.RenderWorldLastEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.Render;

public class Indicators extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public float opacity = 50.0F;
   @Config
   public String displayMode = "Both";
   @Config
   public String renderMode = "3D Full";
   @Config
   public boolean snowball = false;
   @Config
   public boolean egg = false;
   @Config
   public boolean arrow = true;
   @Config
   public boolean fireball = true;
   @Config
   public boolean pearl = true;
   @Config
   public float snowballExpand = 0.0F;
   @Config
   public float eggExpand = 0.0F;
   @Config
   public float arrowExpand = 0.0F;
   @Config
   public float fireballExpand = 0.0F;
   @Config
   public float pearlExpand = 0.0F;
   @Config
   public int radius = 30;
   @Config
   public float scale = 0.7F;
   private static final int MAX_INCOMING = 10;
   private static final double MAX_DISTANCE = 64.0D;

   public Indicators() {
      super("Indicators", Module.Category.Render);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Highlights dangerous projectiles.");
      this.addMode(new ModeValue("Mode", Arrays.asList("Both", "Incoming", "ESP"), "displayMode", this));
      this.addMode(new ModeValue("Render", Arrays.asList("3D Full", "3D Outline", "2D Full", "2D Outline"), "renderMode", this));
      this.addOpacity(new OpacityValue("Opacity", "opacity", this));
      this.addSlider(new SliderValue("Scale", 0.5D, 1.5D, 0.05D, (String)null, "scale", this, Float.TYPE));
      this.addSlider(new SliderValue("Radius", 10.0D, 100.0D, 5.0D, (String)null, "radius", this, Integer.TYPE));
      this.addExpand(new ExpandValue("§fSnowballs", (e) -> {
         e.addToggle(new ToggleValue("Show", "snowball", this));
         e.addSlider(new SliderValue("Expand", 0.0D, 1.0D, 0.1D, "x", "snowballExpand", this, Float.class));
      }));
      this.addExpand(new ExpandValue("§eEggs", (e) -> {
         e.addToggle(new ToggleValue("Show", "egg", this));
         e.addSlider(new SliderValue("Expand", 0.0D, 1.0D, 0.1D, "x", "eggExpand", this, Float.class));
      }));
      this.addExpand(new ExpandValue("§cArrows", (e) -> {
         e.addToggle(new ToggleValue("Show", "arrow", this));
         e.addSlider(new SliderValue("Expand", 0.0D, 1.0D, 0.1D, "x", "arrowExpand", this, Float.class));
      }));
      this.addExpand(new ExpandValue("§4Fireballs", (e) -> {
         e.addToggle(new ToggleValue("Show", "fireball", this));
         e.addSlider(new SliderValue("Expand", 0.0D, 1.0D, 0.1D, "x", "fireballExpand", this, Float.class));
      }));
      this.addExpand(new ExpandValue("§5Ender Pearls", (e) -> {
         e.addToggle(new ToggleValue("Show", "pearl", this));
         e.addSlider(new SliderValue("Expand", 0.0D, 1.0D, 0.1D, "x", "pearlExpand", this, Float.class));
      }));
   }

   @EventTarget
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         boolean is3D = this.renderMode.equals("3D Full") || this.renderMode.equals("3D Outline");
         boolean shouldFill = this.renderMode.equals("3D Full") || this.renderMode.equals("2D Full");
         int convertedOpacity = ColorUtil.convertOpacity(this.opacity);
         Color snowballColor = ColorUtil.getColor(255, 255, 255, convertedOpacity);
         Color eggColor = ColorUtil.getColor(255, 255, 85, convertedOpacity);
         Color arrowColor = ColorUtil.getColor(255, 85, 85, convertedOpacity);
         Color fireballColor = ColorUtil.getColor(170, 0, 0, convertedOpacity);
         Color pearlColor = ColorUtil.getColor(170, 0, 170, convertedOpacity);
         Iterator var10 = this.mc.theWorld.loadedEntityList.iterator();

         while(var10.hasNext()) {
            Entity entity = (Entity)var10.next();
            float expand = getExpandValue(entity);
            if (entity instanceof EntitySnowball && this.snowball) {
               Render.drawEntityBox(entity, is3D, shouldFill, snowballColor, !shouldFill, snowballColor, (double)expand, (double)expand, (double)expand, false);
            }

            if (entity instanceof EntityEgg && this.egg) {
               Render.drawEntityBox(entity, is3D, shouldFill, eggColor, !shouldFill, eggColor, (double)expand, (double)expand, (double)expand, false);
            }

            if (entity instanceof EntityArrow && this.arrow) {
               Render.drawEntityBox(entity, is3D, shouldFill, arrowColor, !shouldFill, arrowColor, (double)expand, (double)expand, (double)expand, false);
            }

            if (entity instanceof EntityFireball && this.fireball) {
               Render.drawEntityBox(entity, is3D, shouldFill, fireballColor, !shouldFill, fireballColor, (double)expand, (double)expand, (double)expand, false);
            }

            if (entity instanceof EntityEnderPearl && this.pearl) {
               Render.drawEntityBox(entity, is3D, shouldFill, pearlColor, !shouldFill, pearlColor, (double)expand, (double)expand, (double)expand, false);
            }
         }

      }
   }

   @EventTarget
   public void onRenderGameOverlay(RenderGameOverlayEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (!this.displayMode.equals("ESP")) {
            EntityPlayerSP player = this.mc.thePlayer;
            int renderRadius = this.radius;
            float renderScale = this.scale;
            ScaledResolution resolution = new ScaledResolution(this.mc);
            int centerX = resolution.getScaledWidth() / 2;
            int centerY = resolution.getScaledHeight() / 2;
            List<Entity> threats = new ArrayList();
            Iterator var9 = this.mc.theWorld.loadedEntityList.iterator();

            while(var9.hasNext()) {
               Entity entity = (Entity)var9.next();
               if (getProjectileItem(entity) != null && isThreat(entity, player)) {
                  threats.add(entity);
               }
            }

            if (!threats.isEmpty()) {
               threats.sort(Comparator.comparingDouble((entityx) -> {
                  return (double)entityx.getDistanceToEntity(player);
               }));
               int renderCount = Math.min(10, threats.size());

               for(int index = renderCount - 1; index >= 0; --index) {
                  Entity entity = (Entity)threats.get(index);
                  ItemStack itemStack = getProjectileItem(entity);
                  if (itemStack != null) {
                     double distance = (double)entity.getDistanceToEntity(player);
                     renderIncoming(entity, itemStack, distance, player, centerX, centerY, renderRadius, renderScale);
                  }
               }

            }
         }
      }
   }

   private static void renderIncoming(Entity entity, ItemStack itemStack, double distance, EntityPlayerSP player, int centerX, int centerY, int renderRadius, float renderScale) {
      Vec3 pos = getIndicatorPosition(entity, player, (float)renderRadius);
      if (!(pos.xCoord * pos.xCoord + pos.yCoord * pos.yCoord < 1.0E-6D)) {
         float itemCenterX = (float)((double)centerX + pos.xCoord);
         float itemCenterY = (float)((double)centerY + pos.yCoord);
         Vec3 direction = (new Vec3(pos.xCoord, pos.yCoord, 0.0D)).normalize();
         float directionX = (float)direction.xCoord;
         float directionY = (float)direction.yCoord;
         float itemHalfScale = 8.0F * renderScale;
         float arrowScale = 5.0F * renderScale;
         float objectOffset = 3.0F * renderScale;
         float absoluteDirectionX = Math.abs(directionX);
         float absoluteDirectionY = Math.abs(directionY);
         float itemExtend = itemHalfScale * absoluteDirectionX + itemHalfScale * absoluteDirectionY;
         float arrowOffset = itemExtend + objectOffset + arrowScale / 2.0F;
         float arrowX = itemCenterX + directionX * arrowOffset;
         float arrowY = itemCenterY + directionY * arrowOffset;
         float arrowAngle = (float)Math.toDegrees(Math.atan2((double)directionY, (double)directionX)) + 90.0F;
         Render.drawArrow(arrowX, arrowY, arrowAngle, arrowScale * 1.4F, ColorUtil.rgb(35, 35, 35));
         Render.drawArrow(arrowX, arrowY, arrowAngle, arrowScale, getArrowColor(distance));
         Render.drawItemIcon(itemStack, itemCenterX - itemHalfScale, itemCenterY - itemHalfScale, renderScale);
      }
   }

   private static boolean isThreat(Entity entity, EntityPlayer player) {
      if (!getEnabledItem(entity)) {
         return false;
      } else {
         Vec3 motion = new Vec3(entity.motionX, entity.motionY, entity.motionZ);
         if (motion.lengthVector() < 0.05D) {
            return false;
         } else {
            Vec3 toPlayer = new Vec3(player.posX - entity.posX, player.posY + (double)player.getEyeHeight() - entity.posY, player.posZ - entity.posZ);
            motion = motion.normalize();
            toPlayer = toPlayer.normalize();
            return motion.dotProduct(toPlayer) > 0.85D;
         }
      }
   }

   private static int getArrowColor(double distance) {
      float dist = (float)Math.max(0.0D, Math.min(1.0D, distance / 64.0D));
      float saturation = (float)Math.sqrt((double)dist);
      int red = 255;
      int greenBlue = Math.round(255.0F * saturation);
      return -65536 | greenBlue << 8 | greenBlue;
   }

   private static Vec3 getIndicatorPosition(Entity entity, EntityPlayer player, float radius) {
      double x = entity.posX - player.posX;
      double d = entity.posZ - player.posZ;
      float yaw = (float)Math.toRadians((double)player.rotationYaw);
      double sin = Math.sin((double)yaw);
      double cos = Math.cos((double)yaw);
      double rotatedX = x * cos + d * sin;
      double rotatedZ = d * cos - x * sin;
      double length = Math.sqrt(rotatedX * rotatedX + rotatedZ * rotatedZ);
      if (length < 0.001D) {
         return new Vec3(0.0D, 0.0D, 0.0D);
      } else {
         rotatedX /= length;
         rotatedZ /= length;
         return new Vec3((double)((float)(-rotatedX * (double)radius)), (double)((float)(-rotatedZ * (double)radius)), 0.0D);
      }
   }

   private static ItemStack getProjectileItem(Entity entity) {
      if (entity instanceof EntitySnowball) {
         return new ItemStack(Items.snowball);
      } else if (entity instanceof EntityEgg) {
         return new ItemStack(Items.egg);
      } else if (entity instanceof EntityArrow) {
         return new ItemStack(Items.arrow);
      } else if (entity instanceof EntityFireball) {
         return new ItemStack(Items.fire_charge);
      } else {
         return entity instanceof EntityEnderPearl ? new ItemStack(Items.ender_pearl) : null;
      }
   }

   private static boolean getEnabledItem(Entity entity) {
      Indicators i = (Indicators)Module.get(Indicators.class);
      if (i.snowball && entity instanceof EntitySnowball) {
         return true;
      } else if (i.egg && entity instanceof EntityEgg) {
         return true;
      } else if (i.arrow && entity instanceof EntityArrow) {
         return true;
      } else if (i.fireball && entity instanceof EntityFireball) {
         return true;
      } else {
         return i.pearl && entity instanceof EntityEnderPearl;
      }
   }

   private static float getExpandValue(Entity entity) {
      Indicators i = (Indicators)Module.get(Indicators.class);
      if (entity instanceof EntitySnowball) {
         return i.snowballExpand;
      } else if (entity instanceof EntityEgg) {
         return i.eggExpand;
      } else if (entity instanceof EntityArrow) {
         return i.arrowExpand;
      } else if (entity instanceof EntityFireball) {
         return i.fireballExpand;
      } else {
         return entity instanceof EntityEnderPearl ? i.pearlExpand : 0.0F;
      }
   }
}
