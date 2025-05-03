package dev.matswuuu.wada.menu.top;

import com.google.gson.Gson;
import lombok.Generated;
import ru.cristalix.enginex.Enginex;
import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.ProtocolVersion;
import dev.matswuuu.wada.menu.top.data.TopData;
import dev.matswuuu.wada.menu.top.data.TopSetting;
import dev.matswuuu.wada.menu.top.data.player.PlayerStatisticData;

public class TopMenuManager extends AbstractModule {
   private TopMenu topMenu;
   private TopSetting topSetting;

   @Override
   public void init() {
      Gson gson = new Gson();
      this.registerChannel("menu:top:filter", data -> {
         byte protocolVersion = data.readByte();
         if (protocolVersion == ProtocolVersion.getFiltersTopMenu()) {
            String json = data.readString();
            this.topSetting = (TopSetting)gson.fromJson(json, TopSetting.class);
            if (this.topMenu != null && Enginex.getCurrentScreen() == this.topMenu) {
               this.topMenu.updateFilter();
            }
         }
      });
      this.registerChannel("menu:top:data", data -> {
         byte protocolVersion = data.readByte();
         if (protocolVersion == ProtocolVersion.getRequestDataTopMenu()) {
            String json = data.readString();
            TopData topData = (TopData)gson.fromJson(json, TopData.class);
            if (this.topMenu != null) {
               this.topMenu.setTopData(topData.getStatName(), topData.getData());
            }
         }
      });
      this.registerChannel("menu:top:stats", data -> {
         byte protocolVersion = data.readByte();
         if (protocolVersion == ProtocolVersion.getRequestStatsTopMenu()) {
            String json = data.readString();
            PlayerStatisticData localTopData = (PlayerStatisticData)gson.fromJson(json, PlayerStatisticData.class);
            if (this.topMenu != null) {
               this.topMenu.setLocalData(localTopData);
            }
         }
      });
      this.registerChannel("menu:top:open", data -> {
         byte protocolVersion = data.readByte();
         if (protocolVersion == ProtocolVersion.getOpenTopMenu()) {
            if (this.topMenu != null && this.wada.getMenuManager() != null) {
               this.wada.getMenuManager().open(this.topMenu);
            }
         }
      });
   }

   @Override
   public void load() {
      this.topMenu = new TopMenu(this, this.wada.getMenuManager());
   }

   @Override
   public void unload() {
      this.topSetting = null;
      this.topMenu = null;
   }

   @Generated
   public TopSetting getTopSetting() {
      return this.topSetting;
   }
}
