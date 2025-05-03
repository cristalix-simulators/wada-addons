package dev.matswuuu.wada.menu.top.data.player;

import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import lombok.Value;

@Value
public class PlayerStatisticData {
   private final UUID playerId;
   private final String rawName;
   private final String displayName;
   private final Map<String, String> data;

   @Generated
   public String getRawName() {
      return this.rawName;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   @Generated
   public Map<String, String> getData() {
      return this.data;
   }
}
