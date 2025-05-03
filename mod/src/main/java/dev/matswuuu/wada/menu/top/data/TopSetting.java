package dev.matswuuu.wada.menu.top.data;

import java.util.List;
import lombok.Generated;
import lombok.Value;

@Value

public class TopSetting {
   private final List<FieldData> fieldFilter;
   private final List<FilterData> timeFilter;
   private int defaultIndexTime;

   @Generated
   public List<FieldData> getFieldFilter() {
      return this.fieldFilter;
   }

   @Generated
   public List<FilterData> getTimeFilter() {
      return this.timeFilter;
   }

   @Generated
   public int getDefaultIndexTime() {
      return this.defaultIndexTime;
   }
}
