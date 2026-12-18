package wtf.tatp.meowtils.manager.session;

import java.util.function.BooleanSupplier;

public enum MegaWalls {
   ALL(() -> {
      return SessionManager.megaWalls;
   }),
   LOBBY(() -> {
      return SessionManager.megaWallsLobby;
   }),
   GAME(() -> {
      return SessionManager.megaWallsLobby;
   });

   private final BooleanSupplier supplier;

   private MegaWalls(BooleanSupplier supplier) {
      this.supplier = supplier;
   }

   public boolean isActive() {
      return this.supplier.getAsBoolean();
   }

   public boolean isNotActive() {
      return !this.isActive();
   }
}
