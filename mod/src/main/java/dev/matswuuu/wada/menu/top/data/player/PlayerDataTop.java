package dev.matswuuu.wada.menu.top.data.player;

import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import lombok.Value;

@Value

public class PlayerDataTop {
   private final int position;
   private final UUID playerId;
   private final Map<String, String> textures;
   private final String displayName;
   private final String statValue;

   public String getPrefix() {
      return this.displayName.contains(" §8┃ ") ? this.displayName.split(" §8┃ ")[0] : "§8Игрок";
   }

   public String getNick() {
      return this.displayName.contains(" §8┃ ") ? this.displayName.split(" §8┃ ")[1] : this.displayName;
   }

   @Generated
   public int getPosition() {
      return this.position;
   }

   @Generated
   public UUID getPlayerId() {
      return this.playerId;
   }

   @Generated
   public Map<String, String> getTextures() {
      return this.textures;
   }

   @Generated
   public String getStatValue() {
      return this.statValue;
   }
}
