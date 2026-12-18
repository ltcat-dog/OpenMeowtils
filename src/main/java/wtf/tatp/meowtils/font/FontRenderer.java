package wtf.tatp.meowtils.font;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class FontRenderer {
   private static final int REGULAR_INDEX = 0;
   private static final int BOLD_INDEX = 1;
   private static final int ITALIC_INDEX = 2;
   private static final int BOLD_ITALIC_INDEX = 3;
   private static final int FIRST_CHAR = 32;
   private static final int CHAR_COUNT = 256;
   private static final int SPACING = 2;
   private static final int BORDER = 1;
   private static final float SHADOW_OFFSET = 0.5F;
   private static final int SUB_PIXELS = 4;
   private static final float LARGE_SIZE = 48.0F;
   private static final int MIP_LEVELS = 3;
   private final Shape[][] outlines = new Shape[4][256];
   private final float[][] advances = new float[4][256];
   private final Map<Integer, FontRenderer.Atlas> atlases = new LinkedHashMap(16, 0.75F, true);
   private final FloatBuffer view = BufferUtils.createFloatBuffer(16);
   private final FloatBuffer projection = BufferUtils.createFloatBuffer(16);
   private final IntBuffer viewport = BufferUtils.createIntBuffer(16);
   private final net.minecraft.client.gui.FontRenderer mcFontRenderer;

   public FontRenderer(Font regular, Font bold, Font italic, Font boldItalic) {
      this.mcFontRenderer = Minecraft.getMinecraft().fontRendererObj;
      this.loadOutlines(0, regular);
      this.loadOutlines(1, bold);
      this.loadOutlines(2, italic);
      this.loadOutlines(3, boldItalic);
   }

   public void drawString(String text, float x, float y, int color, float size) {
      this.drawText(text, x, y, color, size, false);
   }

   public void drawStringWithShadow(String text, float x, float y, int color, float size) {
      this.drawText(text, x, y, color, size, true);
   }

   public void drawScaledString(String text, float x, float y, int color, float size) {
      this.drawText(text, x, y + 7.5F * size / 10.0F, color, size, false);
   }

   public void drawScaledStringWithShadow(String text, float x, float y, int color, float size) {
      this.drawText(text, x, y + 7.5F * size / 10.0F, color, size, true);
   }

   public float getStringWidth(String text, float size) {
      if (text != null && !text.isEmpty() && !(size <= 0.0F)) {
         int length = text.length();
         int type = 0;
         float width = 0.0F;

         for(int i = 0; i < length; ++i) {
            char c = text.charAt(i);
            if (c == 167 && i + 1 < length) {
               type = nextType(type, Character.toLowerCase(text.charAt(i + 1)));
               ++i;
            } else if (c < 256 && this.outlines[type][c] != null) {
               width += this.advances[type][c] * size;
            } else {
               width += (float)this.mcFontRenderer.getCharWidth(c) * size / 10.0F;
            }
         }

         return width;
      } else {
         return 0.0F;
      }
   }

   private void drawText(String text, float x, float y, int color, float size, boolean shadow) {
      if (text != null && !text.isEmpty() && !(size <= 0.0F)) {
         if (color >>> 24 != 0) {
            GL11.glGetFloat(2982, this.view);
            GL11.glGetFloat(2983, this.projection);
            GL11.glGetInteger(2978, this.viewport);
            float pixelsX = this.view.get(0) * this.projection.get(0) * (float)this.viewport.get(2) / 2.0F;
            float pixelsY = -this.view.get(5) * this.projection.get(5) * (float)this.viewport.get(3) / 2.0F;
            boolean onScreen = this.projection.get(3) == 0.0F && this.projection.get(7) == 0.0F && this.projection.get(11) == 0.0F && this.view.get(1) == 0.0F && this.view.get(4) == 0.0F && pixelsX > 0.0F && pixelsY > 0.0F;
            GlStateManager.pushMatrix();
            float offset;
            if (onScreen) {
               offset = (float)this.viewport.get(0) + (this.projection.get(0) * this.view.get(12) + this.projection.get(12) + 1.0F) * (float)this.viewport.get(2) / 2.0F;
               float originY = (1.0F - this.projection.get(5) * this.view.get(13) - this.projection.get(13)) * (float)this.viewport.get(3) / 2.0F;
               GlStateManager.scale(1.0F / pixelsX, 1.0F / pixelsY, 1.0F);
               GlStateManager.translate(-offset, -originY, 0.0F);
               x = offset + x * pixelsX;
               y = (float)Math.round(originY + y * pixelsY);
               size *= pixelsX;
            }

            if (shadow) {
               offset = onScreen ? (float)Math.max(1, Math.round(0.5F * size / 10.0F)) : 0.5F * size / 10.0F;
               this.renderGlyphs(text, x + offset, y + offset, color, size, true, onScreen);
            }

            this.renderGlyphs(text, x, y, color, size, false, onScreen);
            GlStateManager.popMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private void renderGlyphs(String text, float x, float y, int baseColor, float size, boolean shadow, boolean onScreen) {
      boolean large = !onScreen || size > 48.0F;
      float glyphScale = large ? size / 48.0F : 1.0F;
      int length = text.length();
      float shade = shadow ? 0.25F : 1.0F;
      int baseRed = (int)((float)(baseColor >> 16 & 255) * shade);
      int baseGreen = (int)((float)(baseColor >> 8 & 255) * shade);
      int baseBlue = (int)((float)(baseColor & 255) * shade);
      int alpha = baseColor >>> 24;
      int red = baseRed;
      int green = baseGreen;
      int blue = baseBlue;
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.enableTexture2D();
      GlStateManager.disableAlpha();
      FontRenderer.Atlas atlas = this.atlas(0, size, large);
      GlStateManager.bindTexture(atlas.textureId);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      int type = 0;

      for(int i = 0; i < length; ++i) {
         char c = text.charAt(i);
         int subpixel;
         if (c == 167 && i + 1 < length) {
            char code = Character.toLowerCase(text.charAt(i + 1));
            ++i;
            if (code == 'r') {
               red = baseRed;
               green = baseGreen;
               blue = baseBlue;
            } else {
               subpixel = getRGBFromCode(code);
               if (subpixel != -1) {
                  red = (int)((float)(subpixel >> 16 & 255) * shade);
                  green = (int)((float)(subpixel >> 8 & 255) * shade);
                  blue = (int)((float)(subpixel & 255) * shade);
               }
            }

            subpixel = nextType(type, code);
            if (subpixel != type) {
               type = subpixel;
               tessellator.draw();
               atlas = this.atlas(subpixel, size, large);
               GlStateManager.bindTexture(atlas.textureId);
               worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            }
         } else {
            float glyphX;
            if (c < 256 && this.outlines[type][c] != null) {
               glyphX = x;
               subpixel = 0;
               if (onScreen) {
                  glyphX = (float)Math.floor((double)x);
                  subpixel = Math.round((x - glyphX) * (float)atlas.subpixels);
                  if (subpixel == atlas.subpixels) {
                     subpixel = 0;
                     ++glyphX;
                  }
               }

               FontRenderer.CharacterInfo info = atlas.chars[c * atlas.subpixels + subpixel];
               if (info.width > 0 && info.height > 0) {
                  float texel = 1.0F / (float)atlas.textureSize;
                  float uLeft = (float)info.textureX * texel;
                  float uRight = (float)(info.textureX + info.width) * texel;
                  float vTop = (float)info.textureY * texel;
                  float vBottom = (float)(info.textureY + info.height) * texel;
                  float left = glyphX + info.offsetX * glyphScale;
                  float top = y + info.offsetY * glyphScale;
                  float right = left + (float)info.width * glyphScale;
                  float bottom = top + (float)info.height * glyphScale;
                  worldRenderer.pos((double)left, (double)bottom, 0.0D).tex((double)uLeft, (double)vBottom).color(red, green, blue, alpha).endVertex();
                  worldRenderer.pos((double)right, (double)bottom, 0.0D).tex((double)uRight, (double)vBottom).color(red, green, blue, alpha).endVertex();
                  worldRenderer.pos((double)right, (double)top, 0.0D).tex((double)uRight, (double)vTop).color(red, green, blue, alpha).endVertex();
                  worldRenderer.pos((double)left, (double)top, 0.0D).tex((double)uLeft, (double)vTop).color(red, green, blue, alpha).endVertex();
               }

               x += this.advances[type][c] * size;
            } else {
               glyphX = size / 10.0F;
               tessellator.draw();
               GlStateManager.pushMatrix();
               GlStateManager.translate(x, y, 0.0F);
               GlStateManager.scale(glyphX, glyphX, 1.0F);
               this.mcFontRenderer.drawString(String.valueOf(c), 0.0F, -8.0F, alpha << 24 | red << 16 | green << 8 | blue, false);
               GlStateManager.popMatrix();
               GlStateManager.disableAlpha();
               GlStateManager.enableBlend();
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GlStateManager.bindTexture(atlas.textureId);
               worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
               x += (float)this.mcFontRenderer.getCharWidth(c) * glyphX;
            }
         }
      }

      tessellator.draw();
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
   }

   private static int nextType(int type, char code) {
      if (code == 'l') {
         return type | 1;
      } else if (code == 'o') {
         return type | 2;
      } else if (code == 'r') {
         return 0;
      } else {
         return getRGBFromCode(code) != -1 ? 0 : type;
      }
   }

   private void loadOutlines(int type, Font font) {
      float outlineSize = 1000.0F;
      Font large = font.deriveFont(1000.0F);
      FontRenderContext fontRenderContext = new FontRenderContext((AffineTransform)null, true, true);
      AffineTransform affineTransform = AffineTransform.getScaleInstance(0.0010000000474974513D, 0.0010000000474974513D);

      for(int i = 32; i < 256; ++i) {
         char c = (char)i;
         if (large.canDisplay(c)) {
            GlyphVector glyphVector = large.createGlyphVector(fontRenderContext, String.valueOf(c));
            this.outlines[type][i] = affineTransform.createTransformedShape(glyphVector.getGlyphOutline(0));
            this.advances[type][i] = glyphVector.getGlyphMetrics(0).getAdvanceX() / 1000.0F;
         }
      }

   }

   private FontRenderer.Atlas atlas(int type, float size, boolean large) {
      int pixels = large ? 0 : Math.max(1, Math.round(size * 4.0F));
      int key = pixels << 2 | type;
      FontRenderer.Atlas atlas = (FontRenderer.Atlas)this.atlases.get(key);
      if (atlas != null) {
         return atlas;
      } else {
         if (this.atlases.size() >= 32) {
            Iterator<FontRenderer.Atlas> eldest = this.atlases.values().iterator();
            GlStateManager.deleteTexture(((FontRenderer.Atlas)eldest.next()).textureId);
            eldest.remove();
         }

         atlas = this.bakeAtlas(type, large ? 48.0F : (float)pixels / 4.0F, large);
         this.atlases.put(key, atlas);
         return atlas;
      }
   }

   private FontRenderer.Atlas bakeAtlas(int type, float pixelSize, boolean large) {
      int subpixels = large ? 1 : 4;
      int spacing = large ? 8 : 2;
      int glyphCount = 256 * subpixels;
      Shape[] shapes = new Shape[glyphCount];
      Rectangle[] bounds = new Rectangle[glyphCount];

      int textureSize;
      for(int c = 32; c < 256; ++c) {
         if (this.outlines[type][c] != null) {
            for(int s = 0; s < subpixels; ++s) {
               textureSize = c * subpixels + s;
               shapes[textureSize] = (new AffineTransform((double)pixelSize, 0.0D, 0.0D, (double)pixelSize, (double)s / (double)subpixels, 0.0D)).createTransformedShape(this.outlines[type][c]);
               Rectangle2D b = shapes[textureSize].getBounds2D();
               if (b.isEmpty()) {
                  bounds[textureSize] = new Rectangle();
               } else {
                  int minX = (int)Math.floor(b.getMinX());
                  int minY = (int)Math.floor(b.getMinY());
                  bounds[textureSize] = new Rectangle(minX, minY, (int)Math.ceil(b.getMaxX()) - minX, (int)Math.ceil(b.getMaxY()) - minY);
               }
            }
         }
      }

      int[] atlasX = new int[glyphCount];
      int[] atlasY = new int[glyphCount];
      textureSize = 128;

      while(!packGlyphs(textureSize, spacing, bounds, atlasX, atlasY)) {
         textureSize <<= 1;
         if (textureSize > 4096) {
            throw new IllegalStateException("Font atlas does not fit for size: " + pixelSize);
         }
      }

      BufferedImage image = new BufferedImage(textureSize, textureSize, 2);
      Graphics2D g = image.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
      g.setColor(Color.WHITE);
      FontRenderer.CharacterInfo[] chars = new FontRenderer.CharacterInfo[glyphCount];

      for(int i = 0; i < glyphCount; ++i) {
         Rectangle b = bounds[i];
         if (b != null) {
            if (b.width > 0 && b.height > 0) {
               g.setTransform(AffineTransform.getTranslateInstance((double)(atlasX[i] + 1 - b.x), (double)(atlasY[i] + 1 - b.y)));
               g.fill(shapes[i]);
               chars[i] = new FontRenderer.CharacterInfo(atlasX[i], atlasY[i], b.width + 2, b.height + 2, (float)(b.x - 1), (float)(b.y - 1));
            } else {
               chars[i] = new FontRenderer.CharacterInfo(0, 0, 0, 0, 0.0F, 0.0F);
            }
         }
      }

      g.dispose();
      int[] alphaCurve = new int[256];

      for(int i = 0; i < 256; ++i) {
         alphaCurve[i] = (int)(Math.pow((double)((float)i / 255.0F), 0.8500000238418579D) * 255.0D + 0.5D);
      }

      int[] pixels = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();

      int levels;
      for(levels = 0; levels < pixels.length; ++levels) {
         pixels[levels] = alphaCurve[pixels[levels] >>> 24] << 24 | 16777215;
      }

      levels = large ? 3 : 0;
      int texture = GL11.glGenTextures();
      GlStateManager.bindTexture(texture);
      uploadAtlas(pixels, textureSize, levels);
      GL11.glTexParameteri(3553, 33085, levels);
      GL11.glTexParameteri(3553, 10241, large ? 9987 : 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10242, 33071);
      GL11.glTexParameteri(3553, 10243, 33071);
      return new FontRenderer.Atlas(textureSize, subpixels, texture, chars);
   }

   private static boolean packGlyphs(int textureSize, int spacing, Rectangle[] bounds, int[] glyphX, int[] glyphY) {
      int x = spacing;
      int y = spacing;
      int lineHeight = 0;

      for(int i = 0; i < bounds.length; ++i) {
         Rectangle bound = bounds[i];
         if (bound != null && bound.width > 0 && bound.height > 0) {
            int width = bound.width + 2;
            int height = bound.height + 2;
            if (spacing + width + spacing > textureSize) {
               return false;
            }

            if (x + width + spacing > textureSize) {
               x = spacing;
               y += lineHeight + spacing;
               lineHeight = 0;
            }

            if (y + height + spacing > textureSize) {
               return false;
            }

            glyphX[i] = x;
            glyphY[i] = y;
            if (height > lineHeight) {
               lineHeight = height;
            }

            x += width + spacing;
         }
      }

      return true;
   }

   private static void uploadAtlas(int[] pixels, int textureSize, int levels) {
      IntBuffer base = BufferUtils.createIntBuffer(pixels.length);
      base.put(pixels).flip();
      GL11.glTexImage2D(3553, 0, 32856, textureSize, textureSize, 0, 32993, 33639, base);
      int[] previous = pixels;

      for(int level = 1; level <= levels; ++level) {
         int previousSize = textureSize >> level - 1;
         int levelSize = textureSize >> level;
         int[] current = new int[levelSize * levelSize];
         IntBuffer buffer = BufferUtils.createIntBuffer(current.length);

         for(int y = 0; y < levelSize; ++y) {
            for(int x = 0; x < levelSize; ++x) {
               int i = y * 2 * previousSize + x * 2;
               int alpha = (previous[i] >>> 24) + (previous[i + 1] >>> 24) + (previous[i + previousSize] >>> 24) + (previous[i + previousSize + 1] >>> 24) + 2 >> 2;
               int index = y * levelSize + x;
               current[index] = alpha << 24 | 16777215;
               buffer.put(index, current[index]);
            }
         }

         GL11.glTexImage2D(3553, level, 32856, levelSize, levelSize, 0, 32993, 33639, buffer);
         previous = current;
      }

   }

   private static int getRGBFromCode(char code) {
      Minecraft mc = Minecraft.getMinecraft();
      if (code >= '0' && code <= '9') {
         return mc.fontRendererObj.getColorCode(code);
      } else {
         return code >= 'a' && code <= 'f' ? mc.fontRendererObj.getColorCode(code) : -1;
      }
   }

   private static final class CharacterInfo {
      final int textureX;
      final int textureY;
      final int width;
      final int height;
      final float offsetX;
      final float offsetY;

      CharacterInfo(int textureX, int textureY, int width, int height, float offsetX, float offsetY) {
         this.textureX = textureX;
         this.textureY = textureY;
         this.width = width;
         this.height = height;
         this.offsetX = offsetX;
         this.offsetY = offsetY;
      }
   }

   private static final class Atlas {
      final int textureSize;
      final int subpixels;
      final int textureId;
      final FontRenderer.CharacterInfo[] chars;

      Atlas(int textureSize, int subpixels, int textureId, FontRenderer.CharacterInfo[] chars) {
         this.textureSize = textureSize;
         this.subpixels = subpixels;
         this.textureId = textureId;
         this.chars = chars;
      }
   }
}
