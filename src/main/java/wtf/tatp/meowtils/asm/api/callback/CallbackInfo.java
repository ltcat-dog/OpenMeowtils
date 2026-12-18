package wtf.tatp.meowtils.asm.api.callback;

public class CallbackInfo {
   private boolean cancelled = false;

   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }
}
