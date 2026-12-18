package wtf.tatp.meowtils.gui.component.subcomponents;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.TextValue;
import wtf.tatp.meowtils.manager.TextureManager;
import wtf.tatp.meowtils.util.ColorUtil;

public class TextComponent extends Component {
   private static final ResourceLocation TEXT_PART = TextureManager.get("textures/gui/text_part.png");
   private static final ResourceLocation TEXT_PART_OVERLAY = TextureManager.get("textures/gui/text_part_overlay.png");
   private static final ResourceLocation TEXT_PART_HOVER = TextureManager.get("textures/gui/text_part_hover.png");
   private static final long BLINK_TIME = 400L;
   private static final int MAX_TEXT_LENGTH = 256;
   private static final int BOX_WIDTH = 80;
   private static final int TEXT_X = 5;
   private static final int TEXT_Y = 8;
   private static final float TEXT_SCALE = 5.0F;
   private static final int PLACEHOLDER_COLOR;
   private static final int VALUE_COLOR;
   public final TextValue textValue;
   public final ModuleComponent moduleComponent;
   public int offset;
   private final String description;
   private final String prefix;
   private boolean hovered;
   private boolean focused;
   private static TextComponent focusedPart;

   public static boolean isTyping() {
      return focusedPart != null && focusedPart.focused;
   }

   public TextComponent(TextValue textValue, ModuleComponent moduleComponent, int offset, String prefix) {
      this.textValue = textValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
      this.description = textValue.getDescription();
      this.prefix = prefix == null ? "" : prefix;
   }

   public void render() {
      int x = GuiUtil.backgroundX(this.moduleComponent);
      int y = GuiUtil.backgroundY(this.moduleComponent, this.offset);
      String raw = this.textValue.get();
      boolean showPlaceholder = (raw == null || raw.isEmpty()) && !this.focused;
      String shown = showPlaceholder ? this.description : (raw == null ? "" : raw);
      int valueColor = showPlaceholder ? PLACEHOLDER_COLOR : VALUE_COLOR;
      int textX = x + 5;
      int textY = y + 8;
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GuiUtil.drawAsset(TEXT_PART, (float)x, (float)y);
      GlStateManager.color(GuiUtil.getRed(), GuiUtil.getGreen(), GuiUtil.getBlue(), 1.0F);
      GuiUtil.drawAsset(TEXT_PART_OVERLAY, (float)x, (float)y);
      GuiUtil.resetColor();
      if (this.hovered) {
         GuiUtil.drawAsset(TEXT_PART_HOVER, (float)x, (float)y);
      }

      int prefixWidth = 0;
      if (!this.prefix.isEmpty()) {
         GuiUtil.drawStringWithShadow(this.prefix + ":", (float)textX, (float)textY, -1, 5.0F);
         prefixWidth = (int)GuiUtil.getStringWidth(this.prefix + ":", 5.0F);
      }

      int inputTextX = textX + prefixWidth;
      if (prefixWidth > 0) {
         inputTextX += 2;
      }

      int boxRightX = x + 80;
      int maxTextWidth = Math.max(0, boxRightX - inputTextX - 4);

      String displayText;
      for(displayText = shown; GuiUtil.getStringWidth(displayText, 5.0F) > (float)maxTextWidth && !displayText.isEmpty(); displayText = displayText.substring(1)) {
      }

      GuiUtil.drawStringWithShadow(displayText, (float)inputTextX, (float)textY, valueColor, 5.0F);
      if (this.focused) {
         boolean blinkOn = System.currentTimeMillis() / 400L % 2L == 0L;
         if (blinkOn) {
            int shownWidth = (int)GuiUtil.getStringWidth(displayText, 5.0F);
            int currentX = inputTextX + shownWidth + 1;
            GuiUtil.drawString("I", (float)currentX, (float)textY, VALUE_COLOR, 5.0F);
         }
      }

      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = this.isMouseOnButton(mouseX, mouseY);
   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (!this.moduleComponent.open) {
         return false;
      } else if (button == 0 && this.isMouseOnButton(mouseX, mouseY)) {
         if (focusedPart != null && focusedPart != this) {
            focusedPart.focused = false;
         }

         this.focused = true;
         focusedPart = this;
         return false;
      } else {
         if (this.focused && (button == 0 || button == 1 || button == 2)) {
            this.focused = false;
            if (focusedPart == this) {
               focusedPart = null;
            }
         }

         return false;
      }
   }

   public void keyTyped(char typedChar, int key) {
      if (this.moduleComponent.open) {
         if (this.focused) {
            String current;
            if (!GuiScreen.isKeyComboCtrlV(key)) {
               if (key != 1 && key != 28) {
                  if (key == 14) {
                     current = this.textValue.get();
                     if (current == null) {
                        current = "";
                     }

                     if (!current.isEmpty()) {
                        this.textValue.set(current.substring(0, current.length() - 1));
                     }

                  } else {
                     if (ChatAllowedCharacters.isAllowedCharacter(typedChar)) {
                        current = this.textValue.get();
                        if (current == null) {
                           current = "";
                        }

                        if (current.length() < 256) {
                           this.textValue.set(current + typedChar);
                        }
                     }

                  }
               } else {
                  this.focused = false;
                  if (focusedPart == this) {
                     focusedPart = null;
                  }

               }
            } else {
               String clipboard = GuiScreen.getClipboardString();
               if (clipboard != null && !clipboard.isEmpty()) {
                  current = this.textValue.get();
                  if (current == null) {
                     current = "";
                  }

                  StringBuilder sb = new StringBuilder(current);

                  for(int i = 0; i < clipboard.length() && sb.length() < 256; ++i) {
                     char c = clipboard.charAt(i);
                     if (ChatAllowedCharacters.isAllowedCharacter(c)) {
                        sb.append(c);
                     }
                  }

                  this.textValue.set(sb.toString());
               }
            }
         }
      }
   }

   public boolean isMouseOnButton(int mouseX, int mouseY) {
      return GuiUtil.isInside(mouseX, mouseY, (float)GuiUtil.backgroundX(this.moduleComponent), (float)GuiUtil.backgroundY(this.moduleComponent, this.offset), 80.0F, 12.0F);
   }

   static {
      PLACEHOLDER_COLOR = ColorUtil.getRGBFromFormatting(EnumChatFormatting.GRAY);
      VALUE_COLOR = ColorUtil.getRGBFromFormatting(EnumChatFormatting.WHITE);
      focusedPart = null;
   }
}
