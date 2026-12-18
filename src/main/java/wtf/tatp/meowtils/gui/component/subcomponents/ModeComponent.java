package wtf.tatp.meowtils.gui.component.subcomponents;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class ModeComponent extends Component {
   private static final ResourceLocation MODE_TOP = TextureManager.get("textures/gui/modepart/mode_top.png");
   private static final ResourceLocation MODE_TOP_OUTLINE = TextureManager.get("textures/gui/modepart/mode_top_outline.png");
   private static final ResourceLocation MODE_NOT_EXPANDED = TextureManager.get("textures/gui/modepart/mode_not_expanded.png");
   private static final ResourceLocation MODE_NOT_EXPANDED_OUTLINE = TextureManager.get("textures/gui/modepart/mode_not_expanded_outline.png");
   private static final ResourceLocation MODE_NOT_EXPANDED_HOVER = TextureManager.get("textures/gui/modepart/mode_not_expanded_hover.png");
   private static final ResourceLocation MODE_BOTTOM = TextureManager.get("textures/gui/modepart/mode_bottom.png");
   private static final ResourceLocation MODE_BOTTOM_OUTLINE = TextureManager.get("textures/gui/modepart/mode_bottom_outline.png");
   private static final ResourceLocation MODE_BOTTOM_HOVER = TextureManager.get("textures/gui/modepart/mode_bottom_hover.png");
   private static final ResourceLocation MODE_MIDDLE = TextureManager.get("textures/gui/modepart/mode_middle.png");
   private static final ResourceLocation MODE_MIDDLE_OUTLINE = TextureManager.get("textures/gui/modepart/mode_middle_outline.png");
   private static final ResourceLocation MODE_MIDDLE_HOVER = TextureManager.get("textures/gui/modepart/mode_middle_hover.png");
   private static final ResourceLocation MODE_ARROW_DOWN = TextureManager.get("textures/gui/modepart/mode_arrow_down.png");
   private static final ResourceLocation MODE_ARROW_SIDE = TextureManager.get("textures/gui/modepart/mode_arrow_side.png");
   private static final int SPACING = 10;
   private static final int BOX_WIDTH = 80;
   private static final int TEXT_X = 5;
   private static final int TEXT_Y = 8;
   private static final int ARROW_X = 72;
   private static final int ARROW_Y = 4;
   private static final int ARROW_SIZE = 5;
   public final ModeValue modeValue;
   public final ModuleComponent moduleComponent;
   private final String name;
   public int offset;
   private boolean hovered;
   public boolean expanded;
   public static ModeComponent expandedPart = null;

   public boolean modeExpanded() {
      return this.expanded;
   }

   public ModeComponent(ModeValue modeValue, ModuleComponent parent, int offset, String name) {
      this.modeValue = modeValue;
      this.moduleComponent = parent;
      this.offset = offset;
      this.name = name;
   }

   public void render() {
      int x = GuiUtil.backgroundX(this.moduleComponent);
      int y = GuiUtil.backgroundY(this.moduleComponent, this.offset);
      boolean showTop = this.expanded && this.modeValue.getModes().size() >= 2;
      String text = this.name + " - " + this.modeValue.getValue();
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      this.renderBox((float)x, (float)y, text, showTop ? MODE_TOP : MODE_NOT_EXPANDED, showTop ? MODE_TOP_OUTLINE : MODE_NOT_EXPANDED_OUTLINE);
      if (this.hovered && !this.expanded) {
         this.renderBox((float)x, (float)y, text, MODE_NOT_EXPANDED_HOVER, MODE_NOT_EXPANDED_OUTLINE);
      }

      GuiUtil.drawTexture(this.expanded ? MODE_ARROW_DOWN : MODE_ARROW_SIDE, (float)(x + 72), (float)(y + 4), 5.0F, 5.0F, true);
   }

   public void renderExpanded(int mouseX, int mouseY) {
      if (this.expanded) {
         List<String> displayModes = this.getDisplayModes();
         int x = GuiUtil.backgroundX(this.moduleComponent);

         for(int i = 0; i < displayModes.size(); ++i) {
            String mode = (String)displayModes.get(i);
            float boxY = this.getOptionY(i);
            boolean last = i == displayModes.size() - 1;
            ResourceLocation outline = last ? MODE_BOTTOM_OUTLINE : MODE_MIDDLE_OUTLINE;
            this.renderBox((float)x, boxY, mode, last ? MODE_BOTTOM : MODE_MIDDLE, outline);
            if (this.isMouseOnBox(mouseX, mouseY, boxY)) {
               this.renderBox((float)x, boxY, mode, last ? MODE_BOTTOM_HOVER : MODE_MIDDLE_HOVER, outline);
            }
         }

      }
   }

   private void renderBox(float x, float y, String text, ResourceLocation texture, ResourceLocation outline) {
      GlStateManager.disableDepth();
      GuiUtil.drawTexture(texture, x, y, 90.0F, 20.0F, true);
      GlStateManager.color(GuiUtil.getRed(), GuiUtil.getGreen(), GuiUtil.getBlue(), 1.0F);
      GuiUtil.drawTexture(outline, x, y, 90.0F, 20.0F, true);
      GuiUtil.resetColor();
      GuiUtil.drawString(text, x + 5.0F, y + 8.0F, -1, 5.0F);
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = this.isMouseOnBox(mouseX, mouseY, (float)GuiUtil.backgroundY(this.moduleComponent, this.offset));
   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (button == 0 && this.moduleComponent.open) {
         if (this.isMouseOnBox(mouseX, mouseY, (float)GuiUtil.backgroundY(this.moduleComponent, this.offset))) {
            if (this.expanded) {
               this.collapse();
            } else {
               this.expanded = true;
               expandedPart = this;
            }

            return true;
         } else {
            if (this.expanded) {
               List<String> displayModes = this.getDisplayModes();

               for(int i = 0; i < displayModes.size(); ++i) {
                  if (this.isMouseOnBox(mouseX, mouseY, this.getOptionY(i))) {
                     this.modeValue.setValue((String)displayModes.get(i));
                     this.collapse();
                     return true;
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public void collapse() {
      this.expanded = false;
      if (expandedPart == this) {
         expandedPart = null;
      }

   }

   public boolean isMouseOverDropdown(int mouseX, int mouseY) {
      float top = (float)GuiUtil.backgroundY(this.moduleComponent, this.offset);
      int boxes = this.expanded ? this.modeValue.getModes().size() : 1;
      return GuiUtil.isInside(mouseX, mouseY, (float)(GuiUtil.backgroundX(this.moduleComponent) + 1), top + 1.0F, 80.0F, (float)boxes * GuiUtil.snapLength(10.0F));
   }

   private boolean isMouseOnBox(int mouseX, int mouseY, float boxY) {
      return GuiUtil.isInside(mouseX, mouseY, (float)(GuiUtil.backgroundX(this.moduleComponent) + 1), boxY + 1.0F, 80.0F, 10.0F);
   }

   private float getOptionY(int index) {
      return (float)GuiUtil.backgroundY(this.moduleComponent, this.offset) + (float)(index + 1) * GuiUtil.snapLength(10.0F);
   }

   private List<String> getDisplayModes() {
      String current = this.modeValue.getValue();
      List<String> displayModes = new ArrayList();
      Iterator var3 = this.modeValue.getModes().iterator();

      while(var3.hasNext()) {
         String m = (String)var3.next();
         if (!m.equals(current)) {
            displayModes.add(m);
         }
      }

      return displayModes;
   }
}
