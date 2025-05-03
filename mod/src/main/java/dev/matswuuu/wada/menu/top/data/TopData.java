package dev.matswuuu.wada.menu.top.data;

import java.util.List;
import lombok.Generated;
import dev.matswuuu.wada.menu.top.data.player.PlayerDataTop;
import lombok.Value;

@Value

public class TopData {
   private final String statName;
   private final List<PlayerDataTop> data;

   @Generated
   public String getStatName() {
      return this.statName;
   }

   @Generated
   public List<PlayerDataTop> getData() {
      return this.data;
   }
}
