package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.GuiOpenEvent;
import wtf.tatp.meowtils.event.MouseInputEvent;
import wtf.tatp.meowtils.event.RenderTickEvent;
import wtf.tatp.meowtils.event.WorldEvent;
import wtf.tatp.meowtils.event.api.EventManager;

@HookTarget(
   normal = "net/minecraft/client/Minecraft",
   intermediary = "net/minecraft/client/Minecraft",
   vanilla = "ave"
)
public class HookMinecraft {
   private static boolean initPre = false;
   private static boolean initPost = false;

   @Inject(
      mcp = "runTick",
      srg = "func_71407_l",
      intermediary = "m_67975642",
      vanilla = "s",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.HEAD
   )
   public static void runTickHead() {
      if (!initPre) {
         Meowtils.preInit();
         initPre = true;
      }

      ClientTickEvent event = new ClientTickEvent(ClientTickEvent.Phase.PRE);
      EventManager.post(event);
   }

   @Inject(
      mcp = "runTick",
      srg = "func_71407_l",
      intermediary = "m_67975642",
      vanilla = "s",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.RETURN
   )
   public static void runTickReturn() {
      if (!initPost) {
         Meowtils.init();
         initPost = true;
      }

      ClientTickEvent event = new ClientTickEvent(ClientTickEvent.Phase.POST);
      EventManager.post(event);
   }

   @Inject(
      mcp = "clickMouse",
      srg = "func_147116_af",
      intermediary = "m_16966855",
      vanilla = "aw",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.HEAD,
      cancellable = true
   )
   public static void clickMouse(CallbackInfo ci) {
      MouseInputEvent event = new MouseInputEvent(MouseInputEvent.Action.LEFT_CLICK);
      EventManager.post(event);
      if (event.isCancelled()) {
         ci.setCancelled(true);
      }

   }

   @Inject(
      mcp = "rightClickMouse",
      srg = "func_147121_ag",
      intermediary = "m_61857590",
      vanilla = "ax",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.HEAD,
      cancellable = true
   )
   public static void rightClickMouse(CallbackInfo ci) {
      MouseInputEvent event = new MouseInputEvent(MouseInputEvent.Action.RIGHT_CLICK);
      EventManager.post(event);
      if (event.isCancelled()) {
         ci.setCancelled(true);
      }

   }

   @Inject(
      mcp = "loadWorld",
      srg = "func_71403_a",
      intermediary = "m_85741928",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/client/multiplayer/WorldClient;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_34399650;)V",
      desVanilla = "(Lbdb;)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void loadWorld(Object worldClient) {
      Minecraft mc = Minecraft.getMinecraft();
      WorldClient worldClientCast = (WorldClient)worldClient;
      WorldEvent event;
      if (mc.theWorld != null) {
         event = new WorldEvent(worldClientCast, WorldEvent.Type.UNLOAD);
         EventManager.post(event);
      }

      if (worldClient != null) {
         event = new WorldEvent(worldClientCast, WorldEvent.Type.LOAD);
         EventManager.post(event);
      }

   }

   @Inject(
      mcp = "runGameLoop",
      srg = "func_71411_J",
      intermediary = "m_97212553",
      vanilla = "av",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.HEAD
   )
   public static void runGameLoopHead() {
      RenderTickEvent event = new RenderTickEvent(RenderTickEvent.Phase.PRE);
      EventManager.post(event);
   }

   @Inject(
      mcp = "runGameLoop",
      srg = "func_71411_J",
      intermediary = "m_97212553",
      vanilla = "av",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.RETURN
   )
   public static void runGameLoopReturn() {
      RenderTickEvent event = new RenderTickEvent(RenderTickEvent.Phase.POST);
      EventManager.post(event);
   }

   @Inject(
      mcp = "displayGuiScreen",
      srg = "func_147108_a",
      intermediary = "m_52715402",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/client/gui/GuiScreen;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_85740840;)V",
      desVanilla = "(Laxu;)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void displayGuiScreen(Object guiScreen) {
      GuiScreen guiScreenCast = (GuiScreen)guiScreen;
      if (guiScreen != null) {
         GuiOpenEvent event = new GuiOpenEvent(guiScreenCast);
         EventManager.post(event);
      }

   }
}
