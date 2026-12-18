package wtf.tatp.meowtils.event;

import wtf.tatp.meowtils.event.api.Event;

public class RenderTickEvent extends Event {
   private final RenderTickEvent.Phase phase;

   public RenderTickEvent(RenderTickEvent.Phase phase) {
      this.phase = phase;
   }

   public RenderTickEvent.Phase getPhase() {
      return this.phase;
   }

   public static enum Phase {
      PRE,
      POST;
   }
}
