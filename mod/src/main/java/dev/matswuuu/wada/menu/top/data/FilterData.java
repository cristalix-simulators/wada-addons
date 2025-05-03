package dev.matswuuu.wada.menu.top.data;

import lombok.Generated;

public class FilterData {
   private final String key;
   private final String displayName;

   @Generated
   public String getKey() {
      return this.key;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   @Generated
   public FilterData(String key, String displayName) {
      this.key = key;
      this.displayName = displayName;
   }
}
