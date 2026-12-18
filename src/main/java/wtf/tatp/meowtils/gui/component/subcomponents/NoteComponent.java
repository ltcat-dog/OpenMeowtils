package wtf.tatp.meowtils.gui.component.subcomponents;

import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.manager.TextureManager;
import wtf.tatp.meowtils.util.ColorUtil;

public class NoteComponent extends Component {
   private static final ResourceLocation ALERT_ICON = TextureManager.get("textures/icon/alert.png");
   private static final ResourceLocation BELL_ICON = TextureManager.get("textures/icon/bell.png");
   private static final ResourceLocation DETECTED_ICON = TextureManager.get("textures/icon/detected.png");
   private static final ResourceLocation FILE_ICON = TextureManager.get("textures/icon/file.png");
   private static final ResourceLocation INFO_ICON = TextureManager.get("textures/icon/info.png");
   private static final ResourceLocation SAFE_ICON = TextureManager.get("textures/icon/safe.png");
   private static final ResourceLocation SERVER_ICON = TextureManager.get("textures/icon/server.png");
   private static final ResourceLocation TIP_ICON = TextureManager.get("textures/icon/tip.png");
   private static final ResourceLocation UNFINISHED_ICON = TextureManager.get("textures/icon/unfinished.png");
   private static final ResourceLocation WARNING_ICON = TextureManager.get("textures/icon/warning.png");
   private static final ResourceLocation TARGET_ICON = TextureManager.get("textures/icon/target.png");
   private static final int ICON_X = 70;
   private static final int ICON_Y = 6;
   private static final int ICON_SIZE = 9;
   private final NoteValue noteValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public NoteComponent(NoteValue noteValue, ModuleComponent moduleComponent, int offset) {
      this.noteValue = noteValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      NoteValue.Type type = this.noteValue.getType();
      ResourceLocation icon = this.getIcon(type);
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      if (icon != null) {
         Color color = this.getIconColor(type);
         GlStateManager.color((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, 1.0F);
         GuiUtil.drawTexture(icon, (float)(this.moduleComponent.frame.getX() + 70), (float)(this.moduleComponent.frame.getScrolledY() + this.offset + 6), 9.0F, 9.0F, false);
         GuiUtil.resetColor();
      }

      GuiUtil.drawComponentText(this.moduleComponent, this.offset, this.noteValue.getName(), this.noteValue.getScale());
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   private ResourceLocation getIcon(NoteValue.Type type) {
      switch(type) {
      case ALERT:
         return ALERT_ICON;
      case BELL:
         return BELL_ICON;
      case DETECTED:
         return DETECTED_ICON;
      case FILE:
         return FILE_ICON;
      case INFO:
         return INFO_ICON;
      case SAFE:
         return SAFE_ICON;
      case SERVER:
         return SERVER_ICON;
      case TIP:
         return TIP_ICON;
      case UNFINISHED:
         return UNFINISHED_ICON;
      case WARNING:
         return WARNING_ICON;
      case TARGET:
         return TARGET_ICON;
      case NONE:
      default:
         return null;
      }
   }

   private Color getIconColor(NoteValue.Type type) {
      switch(type) {
      case ALERT:
         return ColorUtil.GOLD;
      case BELL:
         return ColorUtil.YELLOW;
      case DETECTED:
         return ColorUtil.RED;
      case FILE:
         return ColorUtil.DARK_AQUA;
      case INFO:
         return ColorUtil.WHITE;
      case SAFE:
         return ColorUtil.DARK_GREEN;
      case SERVER:
         return ColorUtil.BLUE;
      case TIP:
         return ColorUtil.GREEN;
      case UNFINISHED:
         return ColorUtil.AQUA;
      case WARNING:
         return ColorUtil.DARK_RED;
      case TARGET:
         return ColorUtil.LIGHT_PURPLE;
      case NONE:
      default:
         return ColorUtil.WHITE;
      }
   }
}
