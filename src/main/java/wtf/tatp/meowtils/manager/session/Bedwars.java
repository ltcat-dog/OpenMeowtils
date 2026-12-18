package wtf.tatp.meowtils.manager.session;

import java.util.function.BooleanSupplier;

public enum Bedwars {
   ALL(() -> {
      return SessionManager.bedwars;
   }),
   LOBBY(() -> {
      return SessionManager.bedwarsLobby;
   }),
   PRACTICE(() -> {
      return SessionManager.bedwarsPractice;
   }),
   PRE_GAME(() -> {
      return SessionManager.bedwarsGamePre;
   }),
   GAME(() -> {
      return SessionManager.bedwarsGame;
   }),
   SOLOS(() -> {
      return SessionManager.bedwarsGameSolos;
   }),
   DOUBLES(() -> {
      return SessionManager.bedwarsGameDoubles;
   }),
   THREES(() -> {
      return SessionManager.bedwarsGameThrees;
   }),
   FOURS(() -> {
      return SessionManager.bedwarsGameFours;
   }),
   ONE_BLOCK(() -> {
      return SessionManager.bedwarsGameOneBlock;
   }),
   FOUR_FOUR(() -> {
      return SessionManager.bedwarsGameFourFour;
   });

   private final BooleanSupplier supplier;

   private Bedwars(BooleanSupplier supplier) {
      this.supplier = supplier;
   }

   public boolean isActive() {
      return this.supplier.getAsBoolean();
   }

   public boolean isNotActive() {
      return !this.isActive();
   }
}
