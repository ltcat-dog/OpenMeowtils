package wtf.tatp.meowtils.module.render;

import java.awt.Color;
import java.util.Arrays;
import java.util.Iterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.RenderWorldLastEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.session.Server;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.NameUtil;
import wtf.tatp.meowtils.util.Render;
import wtf.tatp.meowtils.util.TeamUtil;

public class HitBoxes extends Module {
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
   public String mode = "3D";
   @Config
   public boolean ignoreBots = true;
   @Config
   public boolean useTeamColor = true;
   @Config
   public boolean throughWalls = false;
   @Config
   public boolean fillBox = false;
   @Config
   public boolean players = true;
   @Config
   public boolean forEnemies = true;
   @Config
   public boolean forTeam = true;
   @Config
   public boolean forSelf = false;
   @Config
   public boolean zombies = false;
   @Config
   public boolean skeletons = false;
   @Config
   public boolean blazes = false;
   @Config
   public boolean silverfish = false;
   @Config
   public boolean golems = false;
   @Config
   public boolean withers = false;
   @Config
   public boolean dragons = false;

   public HitBoxes() {
      super("HitBoxes", Module.Category.Render);
      this.tag(Module.ModuleTag.SAFE);
      this.tooltip("Renders a box around selected entities.");
      ColorLink colorLink = new ColorLink("red", "green", "blue", this);
      this.addColor(new ColorValue("Color", colorLink));
      this.addSaturation(new SaturationValue(colorLink));
      this.addBrightness(new BrightnessValue(colorLink));
      this.addMode(new ModeValue("Mode", Arrays.asList("3D", "2D"), "mode", this));
      this.addToggle(new ToggleValue("Ignore bots", "ignoreBots", this));
      this.addToggle(new ToggleValue("Use team color", "useTeamColor", this));
      this.addToggle(new ToggleValue("Through walls", "throughWalls", this));
      this.addToggle(new ToggleValue("Fill box", "fillBox", this));
      this.addExpand(new ExpandValue("Targets", (e) -> {
         e.addToggle(new ToggleValue("Players", "players", this));
         e.addCheck(new CheckValue("For enemies", "forEnemies", this));
         e.addCheck(new CheckValue("For teammates", "forTeam", this));
         e.addCheck(new CheckValue("For self", "forSelf", this));
         e.addToggle(new ToggleValue("Zombies", "zombies", this));
         e.addToggle(new ToggleValue("Skeletons", "skeletons", this));
         e.addToggle(new ToggleValue("Blazes", "blazes", this));
         e.addToggle(new ToggleValue("Silverfish", "silverfish", this));
         e.addToggle(new ToggleValue("Golems", "golems", this));
         e.addToggle(new ToggleValue("Withers", "withers", this));
         e.addToggle(new ToggleValue("Dragons", "dragons", this));
      }));
   }

   @EventTarget
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         Iterator var2 = this.mc.theWorld.loadedEntityList.iterator();

         while(true) {
            Entity entity;
            Color color;
            Color fillColor;
            boolean box;
            boolean depth;
            float expand;
            while(true) {
               do {
                  do {
                     if (!var2.hasNext()) {
                        return;
                     }

                     entity = (Entity)var2.next();
                  } while(entity == null);
               } while(!shouldRender(entity));

               color = getEntityColor(entity);
               fillColor = ColorUtil.getColor(color.getRed(), color.getGreen(), color.getBlue(), 100);
               box = this.mode.equals("3D");
               depth = !this.throughWalls;
               expand = 0.0F;
               if (!(entity instanceof EntityPlayer)) {
                  break;
               }

               EntityPlayer player = (EntityPlayer)entity;
               if ((!this.ignoreBots || !TeamUtil.isBot(player) || !Server.HYPIXEL_REPLAY.isNotActive()) && (this.forSelf || player != this.mc.thePlayer) && (player != this.mc.thePlayer || this.mc.gameSettings.thirdPersonView != 0)) {
                  if (player == this.mc.thePlayer) {
                     depth = false;
                  }

                  if ((this.forTeam || !TeamUtil.isTeam(player) || player == this.mc.thePlayer) && (this.forEnemies || TeamUtil.isTeam(player) || player == this.mc.thePlayer)) {
                     expand = 0.1F;
                     break;
                  }
               }
            }

            if (!box) {
               depth = false;
            }

            Render.drawEntityBox(entity, box, this.fillBox, fillColor, true, color, (double)expand, (double)expand, (double)expand, depth);
         }
      }
   }

   private static boolean shouldRender(Entity entity) {
      HitBoxes h = (HitBoxes)Module.get(HitBoxes.class);
      if (h.players && entity instanceof EntityPlayer) {
         return true;
      } else if (h.zombies && entity instanceof EntityZombie) {
         return true;
      } else if (h.skeletons && entity instanceof EntitySkeleton) {
         return true;
      } else if (h.blazes && entity instanceof EntityBlaze) {
         return true;
      } else if (h.silverfish && entity instanceof EntitySilverfish) {
         return true;
      } else if (h.golems && entity instanceof EntityIronGolem) {
         return true;
      } else if (h.withers && entity instanceof EntityWither) {
         return true;
      } else {
         return h.dragons && entity instanceof EntityDragon;
      }
   }

   private static Color getEntityColor(Entity entity) {
      HitBoxes h = (HitBoxes)Module.get(HitBoxes.class);
      if (!h.useTeamColor) {
         return ColorUtil.getColor(h.red, h.green, h.blue);
      } else if (entity instanceof EntityPlayer) {
         return getNameColor(entity);
      } else if (entity instanceof EntityZombie) {
         return ColorUtil.DARK_GREEN;
      } else if (entity instanceof EntitySkeleton) {
         return ColorUtil.WHITE;
      } else if (entity instanceof EntityBlaze) {
         return ColorUtil.GOLD;
      } else if (entity instanceof EntitySilverfish) {
         return ColorUtil.WHITE;
      } else if (entity instanceof EntityIronGolem) {
         return ColorUtil.DARK_RED;
      } else if (entity instanceof EntityWither) {
         return ColorUtil.AQUA;
      } else {
         return entity instanceof EntityDragon ? ColorUtil.DARK_PURPLE : ColorUtil.WHITE;
      }
   }

   private static Color getNameColor(Entity entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         String formattedName = ScorePlayerTeam.formatPlayerName(player.getTeam(), player.getName());
         return ColorUtil.getColorFromFormatting(NameUtil.getNameColor(formattedName));
      } else {
         return ColorUtil.WHITE;
      }
   }
}
