package wtf.tatp.meowtils.manager.session;

import java.util.function.BooleanSupplier;

public enum Server {
   HYPIXEL(() -> {
      return SessionManager.hypixel;
   }),
   HYPIXEL_REPLAY(() -> {
      return SessionManager.hypixelReplay;
   }),
   UNIVERSAL(() -> {
      return SessionManager.universalServer;
   }),
   MINEPLEX(() -> {
      return SessionManager.mineplex;
   });

   private final BooleanSupplier supplier;

   private Server(BooleanSupplier supplier) {
      this.supplier = supplier;
   }

   public boolean isActive() {
      return this.supplier.getAsBoolean();
   }

   public boolean isNotActive() {
      return !this.isActive();
   }
}
