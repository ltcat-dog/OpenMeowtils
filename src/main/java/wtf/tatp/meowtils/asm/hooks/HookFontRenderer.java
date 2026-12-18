package wtf.tatp.meowtils.asm.hooks;

import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.ModifyVariable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.core.BadgeRenderer;
import wtf.tatp.meowtils.event.RenderStringEvent;
import wtf.tatp.meowtils.event.api.EventManager;

@HookTarget(
   normal = "net/minecraft/client/gui/FontRenderer",
   intermediary = "net/minecraft/unmapped/C_23014920",
   vanilla = "avn"
)
public class HookFontRenderer {
   @ModifyVariable(
      mcp = "renderString",
      srg = "func_180455_b",
      intermediary = "m_83960853",
      vanilla = "b",
      desNormal = "(Ljava/lang/String;FFIZ)I",
      desIntermediary = "(Ljava/lang/String;FFIZ)I",
      desVanilla = "(Ljava/lang/String;FFIZ)I",
      ordinal = 0
   )
   public static String renderString(String text) {
      if (text != null && !text.isEmpty()) {
         RenderStringEvent event = new RenderStringEvent(text);
         EventManager.post(event);
         return BadgeRenderer.sneakNameText(event.getString());
      } else {
         return text;
      }
   }

   @ModifyVariable(
      mcp = "getStringWidth",
      srg = "func_78256_a",
      intermediary = "m_09235706",
      vanilla = "a",
      desNormal = "(Ljava/lang/String;)I",
      desIntermediary = "(Ljava/lang/String;)I",
      desVanilla = "(Ljava/lang/String;)I",
      ordinal = 0
   )
   public static String getStringWidth(String text) {
      if (text != null && !text.isEmpty()) {
         RenderStringEvent event = new RenderStringEvent(text);
         EventManager.post(event);
         return BadgeRenderer.sneakNameText(event.getString());
      } else {
         return text;
      }
   }

   @Inject(
      mcp = "renderString",
      srg = "func_180455_b",
      intermediary = "m_83960853",
      vanilla = "b",
      desNormal = "(Ljava/lang/String;FFIZ)I",
      desIntermediary = "(Ljava/lang/String;FFIZ)I",
      desVanilla = "(Ljava/lang/String;FFIZ)I",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void renderStringBadge(String text, float x, float y, int color, boolean dropShadow) {
      BadgeRenderer.onTabText(text, x, y, dropShadow);
   }
}
