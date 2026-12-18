package wtf.tatp.meowtils.asm.api.callback;

public class CallbackInfoReturnable<T> extends CallbackInfo {
   private T returnValue;

   public CallbackInfoReturnable(T returnValue) {
      this.returnValue = returnValue;
   }

   public void setReturnValue(T returnValue) {
      this.returnValue = returnValue;
      this.setCancelled(true);
   }

   public T getReturnValue() {
      return this.returnValue;
   }
}
