package wtf.tatp.meowtils.asm.api.hook;

public class HookClass {
   private final String internalName;
   private final byte[] bytes;

   public HookClass(String internalName, byte[] bytes) {
      this.internalName = internalName;
      this.bytes = bytes;
   }

   public String getInternalName() {
      return this.internalName;
   }

   public byte[] getBytes() {
      return this.bytes;
   }
}
