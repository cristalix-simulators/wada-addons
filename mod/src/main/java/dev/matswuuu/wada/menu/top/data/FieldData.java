package dev.matswuuu.wada.menu.top.data;

import java.util.List;
import lombok.Generated;
import lombok.Value;

@Value

public class FieldData {
   private final String key;
   private final String displayName;
   private final List<FilterData> statOptions;
   private final List<FilterData> typeOptions;
   private int defaultStatIndex;
   private int defaultTypeIndex;

   @Generated
   public String getKey() {
      return this.key;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   @Generated
   public List<FilterData> getStatOptions() {
      return this.statOptions;
   }

   @Generated
   public List<FilterData> getTypeOptions() {
      return this.typeOptions;
   }

   @Generated
   public int getDefaultStatIndex() {
      return this.defaultStatIndex;
   }

   @Generated
   public int getDefaultTypeIndex() {
      return this.defaultTypeIndex;
   }
}
