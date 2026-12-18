package wtf.tatp.meowtils.manager.session;

import java.util.function.BooleanSupplier;

public enum Duels {
   ALL(() -> {
      return SessionManager.duels;
   }),
   LOBBY(() -> {
      return SessionManager.duelsLobby;
   }),
   BEDWARS(() -> {
      return SessionManager.duelsBedwars;
   });

   private final BooleanSupplier supplier;

   private Duels(BooleanSupplier supplier) {
      this.supplier = supplier;
   }

   public boolean isActive() {
      return this.supplier.getAsBoolean();
   }

   public boolean isNotActive() {
      return !this.isActive();
   }
}
