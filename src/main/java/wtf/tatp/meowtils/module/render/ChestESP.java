package wtf.tatp.meowtils.module.render;

import java.awt.Color;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.PlayerInteractEvent;
import wtf.tatp.meowtils.event.RenderWorldLastEvent;
import wtf.tatp.meowtils.event.WorldEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.Render;

public class ChestESP extends Module {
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
   public int redOpen = 255;
   @Config
   public int greenOpen = 0;
   @Config
   public int blueOpen = 0;
   @Config
   public String mode = "Normal";
   @Config
   public String render = "Full";
   @Config
   public boolean skywarsOnly = false;
   private static final List<BlockPos> HIGHLIGHTED_CHESTS = new CopyOnWriteArrayList();

   public ChestESP() {
      super("ChestESP", Module.Category.Render);
      this.tag(Module.ModuleTag.SAFE);
      this.tooltip("Highlights chests");
      this.addMode(new ModeValue("Mode", Arrays.asList("Opened", "Normal", "Both"), "mode", this));
      this.addMode(new ModeValue("Render", Arrays.asList("Full", "Outline"), "render", this));
      ColorLink color = new ColorLink("red", "green", "blue", this);
      ColorLink openedColor = new ColorLink("redOpen", "greenOpen", "blueOpen", this);
      this.addColor(new ColorValue("Chest color", color));
      this.addSaturation(new SaturationValue(color));
      this.addBrightness(new BrightnessValue(color));
      this.addColor(new ColorValue("Opened color", openedColor));
      this.addToggle(new ToggleValue("Skywars only", "skywarsOnly", this));
      this.addButton(new ButtonValue("Reset opened", 5.0F, () -> {
         HIGHLIGHTED_CHESTS.clear();
         if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
            Meowtils.addMessage("Reset opened chest positions.");
         }

         if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
            NotificationManager.show("ChestESP", "Reset positions.", NotificationManager.Type.INFO, 1000L);
         }

      }));
   }

   @EventTarget
   public void onInteract(PlayerInteractEvent event) {
      if (event.getAction() == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
         if (event.getPlayer() == this.mc.thePlayer) {
            BlockPos pos = event.getPos();
            TileEntity tile = this.mc.theWorld.getTileEntity(pos);
            if (tile instanceof TileEntityChest && !HIGHLIGHTED_CHESTS.contains(pos)) {
               HIGHLIGHTED_CHESTS.add(pos);
            }

         }
      }
   }

   @EventTarget
   public void onWorldUnload(WorldEvent event) {
      if (event.getType() == WorldEvent.Type.UNLOAD) {
         HIGHLIGHTED_CHESTS.clear();
      }
   }

   @EventTarget
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (!this.skywarsOnly || !Skywars.GAME.isNotActive() && !Skywars.MINI.isNotActive()) {
            boolean full = this.render.equals("Full");
            boolean outline = this.render.equals("Outline");
            Iterator var4 = this.mc.theWorld.loadedTileEntityList.iterator();

            while(true) {
               BlockPos pos;
               AxisAlignedBB box;
               Color fillColor;
               Color outlineColor;
               label63:
               while(true) {
                  do {
                     do {
                        TileEntity tile;
                        do {
                           if (!var4.hasNext()) {
                              return;
                           }

                           tile = (TileEntity)var4.next();
                        } while(!(tile instanceof TileEntityChest));

                        pos = tile.getPos();
                     } while(this.mode.equals("Opened") && !HIGHLIGHTED_CHESTS.contains(pos));

                     box = this.mc.theWorld.getBlockState(pos).getBlock().getSelectedBoundingBox(this.mc.theWorld, pos);
                  } while(box == null);

                  boolean opened = HIGHLIGHTED_CHESTS.contains(pos);
                  String var11 = this.mode;
                  byte var12 = -1;
                  switch(var11.hashCode()) {
                  case -1955878649:
                     if (var11.equals("Normal")) {
                        var12 = 1;
                     }
                     break;
                  case -1926712183:
                     if (var11.equals("Opened")) {
                        var12 = 0;
                     }
                     break;
                  case 2076577:
                     if (var11.equals("Both")) {
                        var12 = 2;
                     }
                  }

                  switch(var12) {
                  case 0:
                  case 1:
                     fillColor = ColorUtil.getColor(this.red, this.green, this.blue, 120);
                     outlineColor = ColorUtil.getColor(this.red, this.green, this.blue, 255);
                     break label63;
                  case 2:
                     if (opened) {
                        fillColor = ColorUtil.getColor(this.redOpen, this.greenOpen, this.blueOpen, 120);
                        outlineColor = ColorUtil.getColor(this.redOpen, this.greenOpen, this.blueOpen, 255);
                     } else {
                        fillColor = ColorUtil.getColor(this.red, this.green, this.blue, 120);
                        outlineColor = ColorUtil.getColor(this.red, this.green, this.blue, 255);
                     }
                     break label63;
                  }
               }

               Render.drawBlockBox(box, pos, full, fillColor, outline, outlineColor, 0.06D, 0.06D, 0.06D);
            }
         }
      }
   }
}
