package dev.matswuuu.wada.menu.top;

import com.mojang.authlib.GameProfile;
import dev.xdark.clientapi.entity.EntityPlayer;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.DropDownList;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.Switcher;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.element.VerticalScrollView;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.DropDownListSelectEvent;
import ru.cristalix.enginex.event.element.SwitcherUpdateEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.enginex.util.text.TextUtil;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.top.data.FieldData;
import dev.matswuuu.wada.menu.top.data.FilterData;
import dev.matswuuu.wada.menu.top.data.TopSetting;
import dev.matswuuu.wada.menu.top.data.TopType;
import dev.matswuuu.wada.menu.top.data.player.PlayerDataTop;
import dev.matswuuu.wada.menu.top.data.player.PlayerStatisticData;
import dev.matswuuu.wada.menu.top.element.PlayerBigTopElement;
import dev.matswuuu.wada.menu.top.element.PlayerSimpleTopElement;
import dev.matswuuu.wada.menu.top.modal.PlayerStatisticMenu;

public class TopMenu extends AbstractMenu<Container> {
   private final Map<UUID, GameProfile> cacheFakeGameProfile;
   private final Map<UUID, EntityPlayer> cacheFakeEntityPlayer;
   private final TopMenuManager topMenuManager;
   private final VerticalScrollView<VerticalLayout> topList;
   private final VerticalLayout superTop;
   private final Container loadingData;
   private final Container emptyList;
   private final CarvedRectangle playerStatsPanel;
   private final CarvedRectangle topInfoPanel;
   private final HorizontalLayout filters;
   private final Switcher timeSwitcher;
   private final DropDownList timeDropdown;
   private final Text valueElement;
   private final Map<TopType, String> selectFilter;
   private final PlayerStatisticMenu playerStatisticMenu;
   private String stringValue = "";

   public TopMenu(TopMenuManager topMenuManager, MenuManager menuManager) {
      super(new Container(), menuManager);
      this.cacheFakeGameProfile = new ConcurrentHashMap<>();
      this.cacheFakeEntityPlayer = new ConcurrentHashMap<>();
      this.topMenuManager = topMenuManager;
      this.selectFilter = new ConcurrentHashMap<>();
      this.playerStatisticMenu = new PlayerStatisticMenu(this);
      this.addModal(this.playerStatisticMenu);
      this.setModalAlpha(0.62);
      this.setUseVanillaBackgroundFormat(true);
      this.setHasImageBackground(true);
      Container root = this.getRootElement();
      root.setSize(new V3(1244.0, 658.0));
      Container header = new Container().setSize(new V3(1244.0, 38.0)).setOriginAndAlign(Relative.TOP);
      Text loadingText = new Text().setValue("i18n.wada.menu.top.loading_data").setOriginAndAlign(Relative.CENTER).setScale(new V3(2.0, 2.0));
      this.loadingData = new Container()
         .setEnabled(false)
         .setSize(new V3(1244.0, 610.0))
         .setOriginAndAlign(Relative.BOTTOM)
         .addChild(new AbstractElement[]{loadingText});
      Text emptyText = new Text().setValue("i18n.wada.menu.top.empty_data").setOriginAndAlign(Relative.CENTER).setScale(new V3(2.0, 2.0));
      this.emptyList = new Container()
         .setEnabled(true)
         .setSize(new V3(1244.0, 610.0))
         .setOriginAndAlign(Relative.BOTTOM)
         .addChild(new AbstractElement[]{emptyText});
      this.filters = new HorizontalLayout().setSpacing(10.0).setRenderLayer(2L).setOriginAndAlign(Relative.LEFT);
      this.timeSwitcher = new Switcher("i18n.wada.menu.top.drop_all_time")
         .setEnabled(false)
         .setOriginAndAlign(Relative.RIGHT)
         .setColor(Palette.BACKGROUND_COLOR)
         .setSelectedColor(Palette.BLUE);
      this.timeDropdown = new DropDownList(Collections.singletonList("i18n.wada.menu.top.drop_all_time"))
         .setEnabled(false)
         .setSelected(0, false)
         .setOriginAndAlign(Relative.RIGHT)
         .setColor(Palette.BACKGROUND_COLOR);
      header.addChild(new AbstractElement[]{this.filters, this.timeSwitcher, this.timeDropdown});
      Text position = new Text().setValue("№").setPos(new V3(12.0, 0.0)).setOriginAndAlign(Relative.LEFT);
      Text nickname = new Text().setValue("i18n.wada.menu.top.player").setPos(new V3(80.0, 0.0)).setOriginAndAlign(Relative.LEFT);
      this.valueElement = new Text().setValue("i18n.wada.menu.top.value").setPos(new V3(-10.0, 0.0)).setOriginAndAlign(Relative.RIGHT);
      this.topInfoPanel = new CarvedRectangle()
         .setEnabled(false)
         .setCarveSize(4.0)
         .setSize(new V3(526.0, 38.0))
         .setColor(Palette.WHITE_0)
         .addChild(new AbstractElement[]{position, nickname, this.valueElement});
      Container top = new Container().setSize(new V3(540.0, 610.0)).setOriginAndAlign(Relative.BOTTOM_RIGHT).addChild(new AbstractElement[]{this.topInfoPanel});
      this.topList = (VerticalScrollView<VerticalLayout>)((VerticalScrollView)((VerticalScrollView)new VerticalScrollView()
               .setSize(new V3(526.0, 492.0))
               .setPos(new V3(-14.0, -80.0)))
            .setOriginAndAlign(Relative.BOTTOM_RIGHT))
         .setColor(Palette.BLUE);
      this.topList.getBar().setColor(Palette.BACKGROUND_COLOR);
      this.topList.getHandle().setColor(Palette.GREY_DARK);
      top.addChild(new AbstractElement[]{this.topList});
      this.playerStatsPanel = new CarvedRectangle()
         .setEnabled(false)
         .setSize(new V3(540.0, 66.0))
         .setOriginAndAlign(Relative.BOTTOM_RIGHT)
         .setColor(Palette.BACKGROUND_COLOR);
      Text text = new Text("i18n.wada.menu.top.player_stats").setPos(new V3(14.0, 0.0)).setOriginAndAlign(Relative.LEFT);
      Button view = new Button("i18n.wada.menu.top.button_view_stats", ButtonColor.BLUE).setPos(new V3(-66.0, 0.0)).setOriginAndAlign(Relative.RIGHT);
      view.registerEvent(ButtonLeftActionEvent.class, event -> {
         UUID playerId = Enginex.getPlayer().getUniqueID();
         this.playerStatisticMenu.openMenu(playerId);
      });
      Button stats = new Button("\ue10b", ButtonColor.BLUE).setSize(new V3(38.0, 38.0)).setPos(new V3(-14.0, 0.0)).setOriginAndAlign(Relative.RIGHT);
      stats.getTextElement().setPos(new V3(1.0, 1.0));
      URL url = null;

      try {
         String name = Enginex.getPlayer().getName();
         url = new URL("https://statistics.cristalix.gg/profile/" + name);
      } catch (Exception var15) {
         var15.printStackTrace();
      }

      URL finalUrl = url;
      stats.registerEvent(ButtonLeftActionEvent.class, event -> {
         if (finalUrl != null) {
            Enginex.getClientApi().minecraft().openUrl(finalUrl);
         }
      });
      this.playerStatsPanel.addChild(new AbstractElement[]{text, view, stats});
      top.addChild(new AbstractElement[]{this.playerStatsPanel});
      this.superTop = new VerticalLayout().setSpacing(12.0).setSize(new V3(692.0, 610.0)).setOriginAndAlign(Relative.BOTTOM_LEFT);
      this.rootAddChild(new AbstractElement[]{header, this.loadingData, this.emptyList, this.superTop, top});
   }

   @Override
   public void openMenu() {
      super.openMenu();
      if (this.topMenuManager.getTopSetting() != null) {
         this.updateFilter();
      }
   }

   public void updateFilter() {
      this.stringValue = "";
      this.selectFilter.clear();
      TopSetting topSetting = this.topMenuManager.getTopSetting();
      ArrayList<FilterData> listSwitcher = new ArrayList<>();
      List<FilterData> timeFilter = topSetting.getTimeFilter();
      if (timeFilter.isEmpty()) {
         listSwitcher.add(new FilterData("ALL_TIME", "Все время"));
      } else {
         listSwitcher.addAll(topSetting.getTimeFilter());
      }

      String defaultTime = listSwitcher.get(0).getKey();
      boolean bigTime = listSwitcher.size() > 3;
      this.timeSwitcher.setEnabled(!bigTime);
      this.timeDropdown.setEnabled(bigTime);
      ArrayList<String> listSwitcherString = new ArrayList<>();

      for (FilterData filterData : listSwitcher) {
         listSwitcherString.add(filterData.getDisplayName());
      }

      int defaultIndexTime = Math.min(topSetting.getDefaultIndexTime(), listSwitcherString.size() - 1);
      if (bigTime) {
         double maxSize = this.calculateMaxSize(listSwitcherString);
         this.timeDropdown.setSize(new V3(maxSize, 38.0, 0.0));
         this.timeDropdown.setElements(listSwitcherString.toArray(new String[0]));
         this.timeDropdown.setSelected(defaultIndexTime, false);
         this.timeDropdown.registerEvent(DropDownListSelectEvent.class, event -> {
            int index = event.getIndex();
            FilterData data = listSwitcher.get(index);
            this.selectFilter.put(TopType.TIME, data.getKey());
            this.sendRequestData();
         });
      } else {
         this.timeSwitcher.setNames(listSwitcherString);
         this.timeSwitcher.setSelected(defaultIndexTime, false);
         this.timeSwitcher.registerEvent(SwitcherUpdateEvent.class, event -> {
            int index = event.getIndex();
            FilterData data = listSwitcher.get(index);
            this.selectFilter.put(TopType.TIME, data.getKey());
            this.sendRequestData();
         });
      }

      this.filters.clearChildren();
      this.selectFilter.put(TopType.TIME, defaultTime);
      List<FieldData> globalFilter = topSetting.getFieldFilter();
      if (!globalFilter.isEmpty()) {
         ArrayList<String> firstFilter = new ArrayList<>();

         for (FieldData fieldData : globalFilter) {
            firstFilter.add(fieldData.getDisplayName());
         }

         DropDownList dropDownFirstFilterList = new DropDownList(firstFilter).setSelected(0, false).setColor(Palette.BACKGROUND_COLOR);
         double maxSize = this.calculateMaxSize(firstFilter);
         dropDownFirstFilterList.setSize(new V3(maxSize, 38.0, 0.0));
         dropDownFirstFilterList.registerEvent(DropDownListSelectEvent.class, event -> {
            int select = event.getIndex();
            String saveTime = this.selectFilter.getOrDefault(TopType.TIME, defaultTime);
            this.selectFilter.clear();
            this.selectFilter.put(TopType.TIME, saveTime);
            this.selectFilter(select);
         });
         this.filters.addChild(new AbstractElement[]{dropDownFirstFilterList});
         this.selectFilter(0);
      }
   }

   private void selectFilter(int selectIndex) {
      TopSetting topSetting = this.topMenuManager.getTopSetting();
      List<FieldData> globalFilter = topSetting.getFieldFilter();
      if (!globalFilter.isEmpty()) {
         FieldData getFilter = globalFilter.get(selectIndex);
         this.selectFilter.put(TopType.KEY, getFilter.getKey());
         this.filters.saveAndClearChild(new int[]{0});
         List<FilterData> statistics = getFilter.getStatOptions();
         if (!statistics.isEmpty()) {
            ArrayList<String> names = new ArrayList<>();

            for (FilterData data : statistics) {
               names.add(data.getDisplayName());
            }

            int defaultIndexStatistics = Math.min(getFilter.getDefaultStatIndex(), names.size() - 1);
            DropDownList dropDownFilterList = new DropDownList(names).setSelected(defaultIndexStatistics, false).setColor(Palette.BACKGROUND_COLOR);
            double maxSize = this.calculateMaxSize(names);
            dropDownFilterList.setSize(new V3(maxSize, 38.0, 0.0));
            dropDownFilterList.registerEvent(DropDownListSelectEvent.class, event -> {
               int index = event.getIndex();
               FilterData data = statistics.get(index);
               this.selectFilter.put(TopType.STATISTIC, data.getKey());
               this.sendRequestData();
            });
            this.filters.addChild(new AbstractElement[]{dropDownFilterList});
            this.selectFilter.put(TopType.STATISTIC, statistics.get(defaultIndexStatistics).getKey());
         }

         List<FilterData> types = getFilter.getTypeOptions();
         if (!types.isEmpty()) {
            ArrayList<String> names = new ArrayList<>();

            for (FilterData data : types) {
               names.add(data.getDisplayName());
            }

            int defaultIndexType = Math.min(getFilter.getDefaultTypeIndex(), names.size() - 1);
            DropDownList dropDownFilterList = new DropDownList(names).setSelected(defaultIndexType, false).setColor(Palette.BACKGROUND_COLOR);
            double maxSize = this.calculateMaxSize(names);
            dropDownFilterList.setSize(new V3(maxSize, 38.0, 0.0));
            dropDownFilterList.registerEvent(DropDownListSelectEvent.class, event -> {
               int index = event.getIndex();
               FilterData data = types.get(index);
               this.selectFilter.put(TopType.TYPE, data.getKey());
               this.sendRequestData();
            });
            this.filters.addChild(new AbstractElement[]{dropDownFilterList});
            this.selectFilter.put(TopType.TYPE, types.get(defaultIndexType).getKey());
         }

         this.sendRequestData();
      }
   }

   public void sendRequestData() {
      this.superTop.clearChildren();
      this.topList.clearChildren();
      this.loadingData.setEnabled(true);
      this.playerStatsPanel.setEnabled(false);
      this.topInfoPanel.setEnabled(false);
      this.emptyList.setEnabled(false);
      ModTransfer sendData = new ModTransfer()
         .writeString(this.selectFilter.getOrDefault(TopType.KEY, ""))
         .writeString(this.selectFilter.getOrDefault(TopType.STATISTIC, ""))
         .writeString(this.selectFilter.getOrDefault(TopType.TYPE, ""))
         .writeString(this.selectFilter.getOrDefault(TopType.TIME, ""));
      this.getMenuManager().getWada().getChannelManager().send("top_data_request", sendData);
   }

   public void setLocalData(PlayerStatisticData topListPlayer) {
      this.playerStatisticMenu.setData(topListPlayer);
   }

   public void setTopData(String stringValue, List<PlayerDataTop> topListPlayer) {
      this.superTop.clearChildren();
      this.topList.clearChildren();
      this.stringValue = stringValue;
      this.valueElement.setValue(this.stringValue);
      boolean emptyTop = topListPlayer.isEmpty();
      this.loadingData.setEnabled(false);
      this.playerStatsPanel.setEnabled(!emptyTop);
      this.topInfoPanel.setEnabled(!emptyTop);
      this.emptyList.setEnabled(emptyTop);
      this.topList.setEnabled(!emptyTop);
      if (!emptyTop) {
         ArrayList<PlayerDataTop> topList = new ArrayList<>(topListPlayer);
         topList.sort(Comparator.comparing(PlayerDataTop::getPosition));
         int topSize = topList.size();

         for (PlayerDataTop playerDataTop : topList) {
            int position = playerDataTop.getPosition();
            if (position >= 1 && position <= 3) {
               PlayerBigTopElement bigTopElement = new PlayerBigTopElement(this, playerDataTop);
               this.superTop.addChild(new AbstractElement[]{bigTopElement});
            } else {
               PlayerSimpleTopElement simpleTopElement = new PlayerSimpleTopElement(this, playerDataTop);
               this.topList.addChild(new AbstractElement[]{simpleTopElement});
            }
         }

         if (topSize <= 10) {
            for (int i = topSize + 1; i <= 10; i++) {
               if (i >= 1 && i <= 3) {
                  CarvedRectangle bigTopElement = new CarvedRectangle()
                     .setCarveSize(4.0)
                     .setOutline(2.0)
                     .setSize(new V3(692.0, 194.0))
                     .setColor(Palette.BACKGROUND_COLOR.alpha(0.62));
                  this.superTop.addChild(new AbstractElement[]{bigTopElement});
               } else {
                  CarvedRectangle simpleTopElement = new CarvedRectangle().setSize(new V3(526.0, 64.0)).setColor(Palette.BACKGROUND_COLOR.alpha(0.62));
                  this.topList.addChild(new AbstractElement[]{simpleTopElement});
               }
            }
         }
      }
   }

   public void addCacheFakeGameProfile(UUID playerId, GameProfile cacheFakeGameProfile) {
      this.cacheFakeGameProfile.put(playerId, cacheFakeGameProfile);
   }

   public boolean containsCacheFakeGameProfile(UUID playerId) {
      return this.cacheFakeGameProfile.containsKey(playerId);
   }

   public GameProfile getCacheFakeGameProfile(UUID playerId) {
      return this.cacheFakeGameProfile.getOrDefault(playerId, null);
   }

   public void addCacheFakeEntityPlayer(UUID playerId, EntityPlayer entityPlayer) {
      this.cacheFakeEntityPlayer.put(playerId, entityPlayer);
   }

   public boolean containsCacheFakeEntityPlayer(UUID playerId) {
      return this.cacheFakeEntityPlayer.containsKey(playerId);
   }

   public EntityPlayer getCacheFakeEntityPlayer(UUID playerId) {
      return this.cacheFakeEntityPlayer.getOrDefault(playerId, null);
   }

   public double calculateMaxSize(List<String> listSwitcherString) {
      double maxSize = 0.0;

      for (String name : listSwitcherString) {
         double currentSize = TextUtil.getLocalizedTextWidth(name) + 58.0;
         if (currentSize > maxSize) {
            maxSize = currentSize;
         }
      }

      return maxSize;
   }

   @Generated
   public Map<TopType, String> getSelectFilter() {
      return this.selectFilter;
   }

   @Generated
   public PlayerStatisticMenu getPlayerStatisticMenu() {
      return this.playerStatisticMenu;
   }

   @Generated
   public String getStringValue() {
      return this.stringValue;
   }
}
