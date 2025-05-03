package dev.matswuuu.wada.menu.top.modal;

import dev.matswuuu.wada.menu.top.TopMenu;
import dev.matswuuu.wada.menu.top.data.TopType;
import dev.matswuuu.wada.menu.top.data.player.PlayerStatisticData;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.net.URL;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

public class PlayerStatisticMenu extends GuiModal {

    private static final Double SIZE_X = 380.0;
    private static final Double SIZE_Y = 410.0;
    private final TopMenu topMenu;
    private final VerticalScrollView<VerticalLayout> topList;
    private final Container loadingData;
    private final Container emptyList;
    private final CarvedRectangle infoTop;
    private final Text nickname;
    private UUID playerId;
    private String playerName;

    public PlayerStatisticMenu(TopMenu topMenu) {
        this.topMenu = topMenu;
        this.setCloseOnEsc(true);
        this.setOriginAndAlign(Relative.CENTER);
        CarvedRectangle main = new CarvedRectangle().setSize(new V3(SIZE_X, SIZE_Y)).setOriginAndAlign(Relative.CENTER).setColor(Palette.BACKGROUND_COLOR);
        this.addChild(new AbstractElement[]{main});
        Text backText = new Text().setValue("i18n.wada.menu.top.button_back").setPosY(28.0).setOriginAndAlign(Relative.BOTTOM_LEFT).setColor(Palette.GRAY_LIGHT);
        backText.registerEvent(HoverEvent.class, event -> backText.setColor(event.isHover() ? Palette.WHITE : Palette.GRAY_LIGHT));
        backText.registerEvent(MouseLeftClickEvent.class, event -> this.close());
        Text statsText = new Text().setValue("\ue10b").setPos(new V3(-13.0, 15.0)).setOriginAndAlign(Relative.TOP_RIGHT).setColor(Palette.GRAY_LIGHT);
        statsText.registerEvent(HoverEvent.class, event -> statsText.setColor(event.isHover() ? Palette.WHITE : Palette.GRAY_LIGHT));
        statsText.registerEvent(MouseLeftClickEvent.class, event -> {
            try {
                URL url = new URL("https://statistics.cristalix.gg/profile/" + this.playerName);
                Enginex.getClientApi().minecraft().openUrl(url);
            } catch (Exception var3x) {
                var3x.printStackTrace();
            }
        });
        main.addChild(new AbstractElement[]{backText, statsText});
        Text loadingText = new Text().setValue("i18n.wada.menu.top.loading_data").setOriginAndAlign(Relative.CENTER);
        this.loadingData = new Container()
                .setEnabled(false)
                .setSize(new V3(SIZE_X, SIZE_Y))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(new AbstractElement[]{loadingText});
        Text emptyText = new Text().setValue("i18n.wada.menu.top.empty_data_stats").setOriginAndAlign(Relative.CENTER);
        this.emptyList = new Container()
                .setEnabled(true)
                .setSize(new V3(SIZE_X, SIZE_Y))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(new AbstractElement[]{emptyText});
        this.nickname = new Text().setValue("").setPos(new V3(14.0, 14.0)).setOriginAndAlign(Relative.TOP_LEFT);
        this.infoTop = new CarvedRectangle()
                .setEnabled(false)
                .setSize(new V3(SIZE_X - 38.0, SIZE_Y))
                .setOriginAndAlign(Relative.CENTER)
                .setColor(Palette.WHITE_0);
        Container top = new Container()
                .setSize(new V3(SIZE_X - 38.0, SIZE_Y - 58.0))
                .setPos(new V3(14.0, -14.0))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(new AbstractElement[]{this.infoTop});
        this.topList = (VerticalScrollView<VerticalLayout>) ((VerticalScrollView) new VerticalScrollView()
                .setSize(new V3(SIZE_X - 38.0, SIZE_Y - 58.0))
                .setOriginAndAlign(Relative.TOP_LEFT))
                .setColor(Palette.BLUE);
        this.topList.getBar().setColor(Palette.GREY_DARK);
        this.topList.getHandle().setColor(Palette.GREY_MIDDLE);
        top.addChild(new AbstractElement[]{this.topList});
        main.addChild(new AbstractElement[]{top, this.nickname, this.loadingData, this.emptyList});
        this.setOpenAnimation(0.26, (element, progress) -> main.setScale(topMenu.getScaleGui() * (0.5 + 0.5 * progress)).setAlpha(progress));
        this.setCloseAnimation(0.26, (element, progress) -> main.setScale(topMenu.getScaleGui() * (1.0 - 0.5 * progress)).setAlpha(1.0 - progress));
    }

    public void setData(PlayerStatisticData localDataTop) {
        boolean emptyTop = localDataTop == null;
        this.loadingData.setEnabled(false);
        this.infoTop.setEnabled(!emptyTop);
        this.emptyList.setEnabled(emptyTop);
        if (!emptyTop) {
            this.playerName = localDataTop.getRawName();
            this.nickname.setValue(localDataTop.getDisplayName());

            for (Entry<String, String> dataTop : localDataTop.getData().entrySet()) {
                Text name = new Text().setValue(dataTop.getKey()).setOriginAndAlign(Relative.LEFT);
                Text value = new Text().setValue(dataTop.getValue()).setOriginAndAlign(Relative.RIGHT);
                Container data = new Container().setSize(new V3(SIZE_X - 38.0, 24.0)).addChild(new AbstractElement[]{name, value});
                this.topList.addChild(new AbstractElement[]{data});
            }
        }
    }

    public void sendRequestData() {
        this.topList.clearChildren();
        this.loadingData.setEnabled(true);
        this.infoTop.setEnabled(false);
        this.emptyList.setEnabled(false);
        this.nickname.setValue("");
        if (this.playerId != null) {
            Map<TopType, String> selectFilter = this.topMenu.getSelectFilter();
            ModTransfer sendData = new ModTransfer()
                    .writeString(this.playerId.toString())
                    .writeString(selectFilter.getOrDefault(TopType.KEY, ""))
                    .writeString(selectFilter.getOrDefault(TopType.STATISTIC, ""))
                    .writeString(selectFilter.getOrDefault(TopType.TYPE, ""))
                    .writeString(selectFilter.getOrDefault(TopType.TIME, ""));
            this.topMenu.getMenuManager().getWada().getChannelManager().send("top_stats_request", sendData);
        }
    }

    public void openMenu(UUID playerId) {
        this.playerId = playerId;
        this.sendRequestData();
        this.open();
    }

}
