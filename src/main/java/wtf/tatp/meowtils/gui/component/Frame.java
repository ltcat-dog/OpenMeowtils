package wtf.tatp.meowtils.gui.component;

import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.config.GuiConfig;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.TextureManager;

public class Frame {
   private static final ResourceLocation CATEGORY_OPEN = TextureManager.get("textures/gui/category_expanded.png");
   private static final ResourceLocation CATEGORY_CLOSED = TextureManager.get("textures/gui/category_not_expanded.png");
   private static final ResourceLocation ARROW_UP = TextureManager.get("textures/gui/arrow_up.png");
   private static final ResourceLocation ARROW_DOWN = TextureManager.get("textures/gui/arrow_down.png");
   private static final ResourceLocation DEFAULT_ICON = TextureManager.get("textures/gui/icons/default.png");
   private static final Map<Module.Category, ResourceLocation> ICON_CACHE = new EnumMap(Module.Category.class);
   private static final int CATEGORY_COLOR = (new Color(255, 255, 255)).getRGB();
   private static final GuiConfig GUI_CONFIG;
   private static final int HEADER_Y = -3;
   private static final int HIT_WIDTH = 83;
   private static final int HIT_HEIGHT = 17;
   private static final int TITLE_X = 15;
   private static final int TITLE_Y = 9;
   private static final float TITLE_SCALE = 9.0F;
   private static final int ARROW_X = 70;
   private static final int ARROW_SIZE = 5;
   private static final int ICON_X = 3;
   private static final int ICON_Y = 1;
   private static final int ICON_SIZE = 9;
   private static final float SCROLL_SMOOTHING = 18.0F;
   public ArrayList<Component> components = new ArrayList();
   public Module.Category category;
   public boolean open;
   private int y;
   private int x;
   private boolean isDragging;
   public int dragX;
   public int dragY;
   private boolean wasDragging = false;
   private float scrollTarget = 0.0F;
   private float scrollAnimation = 0.0F;
   private long lastScrollUpdate = 0L;
   private int contentHeight = 0;

   public Frame(Module.Category cat) {
      this.category = cat;
      this.dragX = 0;
      this.isDragging = false;
      this.loadFromConfig();
      this.buildComponents();
   }

   private void buildComponents() {
      int offset = 11;

      for(Iterator var2 = Module.getCategoryModules(this.category).iterator(); var2.hasNext(); offset += 15) {
         Module mod = (Module)var2.next();
         this.components.add(new ModuleComponent(mod, this, offset));
      }

      this.refresh();
   }

   public ArrayList<Component> getComponents() {
      return this.components;
   }

   public int getX() {
      return this.x;
   }

   public int getScrolledY() {
      return this.y - this.getScrollOffset();
   }

   public int getY() {
      return this.y;
   }

   public int getWidth() {
      return 100;
   }

   public void setX(int newX) {
      this.x = newX;
   }

   public void setY(int newY) {
      this.y = newY;
   }

   public void setDrag(boolean drag) {
      this.isDragging = drag;
   }

   public boolean isOpen() {
      return this.open;
   }

   public void setOpen(boolean open) {
      this.open = open;
      this.saveToConfig();
   }

   public boolean isVisible() {
      return this.category != Module.Category.Extensions || Meowtils.loadedExtensions;
   }

   public void rebuild() {
      this.components.clear();
      this.buildComponents();
      this.loadFromConfig();
   }

   public void updatePosition(int mouseX, int mouseY) {
      if (this.isDragging) {
         this.setX(mouseX - this.dragX);
         this.setY(mouseY - this.dragY);
      }

      if (this.wasDragging && !this.isDragging) {
         this.saveToConfig();
      }

      this.wasDragging = this.isDragging;
   }

   public void updateComponents(int mouseX, int mouseY) {
      this.refresh();
      Iterator var3 = this.components.iterator();

      while(var3.hasNext()) {
         Component c = (Component)var3.next();
         c.updateComponent(mouseX, mouseY);
      }

   }

   public void refresh() {
      int offset = 11;

      Component c;
      for(Iterator var2 = this.components.iterator(); var2.hasNext(); offset += c.getHeight()) {
         c = (Component)var2.next();
         c.setOff(offset);
      }

      this.contentHeight = offset - 11;
   }

   public boolean isMouseOnHeader(int mouseX, int mouseY) {
      return GuiUtil.isInside(mouseX, mouseY, (float)(this.x - 1), (float)(this.y + -3), 83.0F, 17.0F);
   }

   public boolean isMouseOnContent(int mouseX, int mouseY) {
      if (this.isVisible() && this.open && !this.components.isEmpty() && !this.isMouseOnHeader(mouseX, mouseY)) {
         float bottom = this.isScrollable() ? this.getCutoffY() - 2.3333333F : this.getClipBottom();
         return GuiUtil.isInside(mouseX, mouseY, (float)(this.x - 1), (float)this.getClipTop(), 86.0F, bottom - (float)this.getClipTop());
      } else {
         return false;
      }
   }

   public boolean isMouseOverFrame(int mouseX, int mouseY) {
      return this.isVisible() && (this.isMouseOnHeader(mouseX, mouseY) || this.isMouseOnContent(mouseX, mouseY));
   }

   private int getClipTop() {
      return this.y + 11 + 1;
   }

   private float getClipBottom() {
      return this.isScrollable() ? this.getCutoffY() + 4.0F : (float)(this.y + 11 + this.getVisibleContentHeight() + 6);
   }

   private float getCutoffY() {
      Component last = (Component)this.components.get(this.components.size() - 1);
      float lastBottom = last instanceof ModuleComponent ? ((ModuleComponent)last).getLastBottom() : (float)(11 + this.contentHeight);
      return (float)(this.y - this.getMaxScroll()) + lastBottom;
   }

   private int getVisibleContentHeight() {
      return this.open ? this.contentHeight : 0;
   }

   public int getMaxScroll() {
      return Math.max(0, this.getVisibleContentHeight() - 240);
   }

   public boolean isScrollable() {
      return this.getMaxScroll() > 0;
   }

   private int getScrollOffset() {
      return (int)this.scrollAnimation;
   }

   public void scroll(int amount) {
      this.scrollTarget = Math.max(0.0F, Math.min(this.scrollTarget + (float)amount, (float)this.getMaxScroll()));
   }

   public void updateScroll() {
      int maxScroll = this.getMaxScroll();
      this.scrollTarget = Math.max(0.0F, Math.min(this.scrollTarget, (float)maxScroll));
      long now = System.nanoTime();
      float deltaSeconds = this.lastScrollUpdate == 0L ? 0.0F : Math.min((float)(now - this.lastScrollUpdate) / 1.0E9F, 0.1F);
      this.lastScrollUpdate = now;
      this.scrollAnimation += (this.scrollTarget - this.scrollAnimation) * (1.0F - (float)Math.exp((double)(-18.0F * deltaSeconds)));
      if (Math.abs(this.scrollTarget - this.scrollAnimation) < 0.05F) {
         this.scrollAnimation = this.scrollTarget;
      }

      this.scrollAnimation = Math.max(0.0F, Math.min(this.scrollAnimation, (float)maxScroll));
   }

   public void resetScroll() {
      this.scrollTarget = 0.0F;
      this.scrollAnimation = 0.0F;
   }

   public void renderFrame() {
      if (this.isVisible()) {
         GuiUtil.resetColor();
         GuiUtil.drawAsset(this.open && !this.components.isEmpty() ? CATEGORY_OPEN : CATEGORY_CLOSED, (float)(this.x - 1), (float)(this.y + -3));
         GuiUtil.drawStringWithShadow(this.category.name(), (float)(this.x + 15), (float)(this.y + 9), CATEGORY_COLOR, 9.0F);
         GuiUtil.resetColor();
         GuiUtil.drawTexture(this.open ? ARROW_DOWN : ARROW_UP, (float)(this.x + 70), (float)(this.y + (this.open ? 2 : 3)), 5.0F, 5.0F, true);
         if (this.open && !this.components.isEmpty()) {
            boolean clip = this.isScrollable();
            boolean cap = clip && (float)this.getScrollOffset() + this.getScrollRemainder() < (float)this.getMaxScroll();
            if (clip) {
               GuiUtil.enableClip((float)this.getClipTop(), cap ? this.getCutoffY() - 2.3333333F : this.getClipBottom());
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, -GuiUtil.snapToTarget(this.scrollAnimation - (float)this.getScrollOffset()), 0.0F);
            Iterator var3 = this.components.iterator();

            while(var3.hasNext()) {
               Component c = (Component)var3.next();
               GlStateManager.pushMatrix();
               c.render();
               GlStateManager.popMatrix();
            }

            GlStateManager.popMatrix();
            if (cap) {
               this.renderCutoffBottom();
            }

            if (clip) {
               GuiUtil.disableClip();
               this.renderScrollbar();
            }
         }

         GuiUtil.resetColor();
         GuiUtil.drawTexture((ResourceLocation)ICON_CACHE.getOrDefault(this.category, DEFAULT_ICON), (float)(this.x + 3), (float)(this.y + 1), 9.0F, 9.0F, false);
      }
   }

   private float getScrollRemainder() {
      float pixels = GuiUtil.pixelsPerUnit();
      return (float)Math.round((this.scrollAnimation - (float)this.getScrollOffset()) * pixels) / pixels;
   }

   private void renderCutoffBottom() {
      float cutoffY = this.getCutoffY();
      float lineY = cutoffY - 2.3333333F;
      float originY = (float)this.getScrolledY() - this.getScrollRemainder();
      GuiUtil.enableClip(lineY, this.getClipBottom());
      Iterator var4 = this.components.iterator();

      while(var4.hasNext()) {
         Component c = (Component)var4.next();
         if (c instanceof ModuleComponent && ((ModuleComponent)c).renderCutoffBottom(originY, lineY, cutoffY)) {
            break;
         }
      }

   }

   private void renderScrollbar() {
      float top = (float)(this.getClipTop() + 2);
      float bottom = this.getCutoffY() - 2.0F;
      float height = bottom - top;
      float thumbHeight = Math.max(8.0F, height * 240.0F / (float)this.getVisibleContentHeight());
      float scroll = this.scrollAnimation / (float)this.getMaxScroll();
      float thumbTop = top + (height - thumbHeight) * scroll;
      float x = (float)(this.x + 81);
      GuiUtil.drawRect(x, thumbTop, x + 1.0F, thumbTop + thumbHeight, GuiUtil.getScrollbarColor());
      GuiUtil.resetColor();
   }

   private void loadFromConfig() {
      switch(this.category) {
      case Meowtils:
         this.x = GUI_CONFIG.meowtilsCategoryX;
         this.y = GUI_CONFIG.meowtilsCategoryY;
         this.open = GUI_CONFIG.meowtilsCategoryExpanded;
         break;
      case Hypixel:
         this.x = GUI_CONFIG.hypixelCategoryX;
         this.y = GUI_CONFIG.hypixelCategoryY;
         this.open = GUI_CONFIG.hypixelCategoryExpanded;
         break;
      case Bedwars:
         this.x = GUI_CONFIG.bedwarsCategoryX;
         this.y = GUI_CONFIG.bedwarsCategoryY;
         this.open = GUI_CONFIG.bedwarsCategoryExpanded;
         break;
      case Skywars:
         this.x = GUI_CONFIG.skywarsCategoryX;
         this.y = GUI_CONFIG.skywarsCategoryY;
         this.open = GUI_CONFIG.skywarsCategoryExpanded;
         break;
      case Render:
         this.x = GUI_CONFIG.renderCategoryX;
         this.y = GUI_CONFIG.renderCategoryY;
         this.open = GUI_CONFIG.renderCategoryExpanded;
         break;
      case Antisnipe:
         this.x = GUI_CONFIG.antisnipeCategoryX;
         this.y = GUI_CONFIG.antisnipeCategoryY;
         this.open = GUI_CONFIG.antisnipeCategoryExpanded;
         break;
      case Utility:
         this.x = GUI_CONFIG.utilityCategoryX;
         this.y = GUI_CONFIG.utilityCategoryY;
         this.open = GUI_CONFIG.utilityCategoryExpanded;
         break;
      case Advanced:
         this.x = GUI_CONFIG.advancedCategoryX;
         this.y = GUI_CONFIG.advancedCategoryY;
         this.open = GUI_CONFIG.advancedCategoryExpanded;
         break;
      case Extensions:
         this.x = GUI_CONFIG.extensionCategoryX;
         this.y = GUI_CONFIG.extensionCategoryY;
         this.open = GUI_CONFIG.extensionCategoryExpanded;
         break;
      default:
         this.x = 5;
         this.y = 5;
         this.open = false;
      }

   }

   private void saveToConfig() {
      switch(this.category) {
      case Meowtils:
         GUI_CONFIG.meowtilsCategoryX = this.x;
         GUI_CONFIG.meowtilsCategoryY = this.y;
         GUI_CONFIG.meowtilsCategoryExpanded = this.open;
         break;
      case Hypixel:
         GUI_CONFIG.hypixelCategoryX = this.x;
         GUI_CONFIG.hypixelCategoryY = this.y;
         GUI_CONFIG.hypixelCategoryExpanded = this.open;
         break;
      case Bedwars:
         GUI_CONFIG.bedwarsCategoryX = this.x;
         GUI_CONFIG.bedwarsCategoryY = this.y;
         GUI_CONFIG.bedwarsCategoryExpanded = this.open;
         break;
      case Skywars:
         GUI_CONFIG.skywarsCategoryX = this.x;
         GUI_CONFIG.skywarsCategoryY = this.y;
         GUI_CONFIG.skywarsCategoryExpanded = this.open;
         break;
      case Render:
         GUI_CONFIG.renderCategoryX = this.x;
         GUI_CONFIG.renderCategoryY = this.y;
         GUI_CONFIG.renderCategoryExpanded = this.open;
         break;
      case Antisnipe:
         GUI_CONFIG.antisnipeCategoryX = this.x;
         GUI_CONFIG.antisnipeCategoryY = this.y;
         GUI_CONFIG.antisnipeCategoryExpanded = this.open;
         break;
      case Utility:
         GUI_CONFIG.utilityCategoryX = this.x;
         GUI_CONFIG.utilityCategoryY = this.y;
         GUI_CONFIG.utilityCategoryExpanded = this.open;
         break;
      case Advanced:
         GUI_CONFIG.advancedCategoryX = this.x;
         GUI_CONFIG.advancedCategoryY = this.y;
         GUI_CONFIG.advancedCategoryExpanded = this.open;
         break;
      case Extensions:
         GUI_CONFIG.extensionCategoryX = this.x;
         GUI_CONFIG.extensionCategoryY = this.y;
         GUI_CONFIG.extensionCategoryExpanded = this.open;
      }

      ConfigManager.save();
   }

   static {
      GUI_CONFIG = ConfigManager.guiConfig;
      Module.Category[] var0 = Module.Category.values();
      int var1 = var0.length;

      for(int var2 = 0; var2 < var1; ++var2) {
         Module.Category cat = var0[var2];
         ResourceLocation resourceLocation = TextureManager.get("textures/gui/icons/" + cat.name().toLowerCase() + ".png");
         ICON_CACHE.put(cat, resourceLocation);
      }

   }
}
