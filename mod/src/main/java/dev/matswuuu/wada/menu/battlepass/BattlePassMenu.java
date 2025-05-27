package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.menu.battlepass.element.mission.BattlePassMissionBlock;
import dev.matswuuu.wada.menu.battlepass.element.BattlePassHeader;
import dev.matswuuu.wada.menu.battlepass.element.reward.BattlePassRewardBlock;
import dev.matswuuu.wada.menu.battlepass.modal.BattlePassBuyModal;
import dev.matswuuu.wada.menu.battlepass.modal.BattlePassGiftModal;
import dev.matswuuu.wada.menu.battlepass.modal.BattlePassSkipLevelModal;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.selector.tabs.Tabs;
import gg.cristalix.enginex.event.element.TabsUpdateEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassMenu extends AbstractMenu<VerticalLayout> {

    @Getter
    BattlePassMenuManager battlePassMenuManager;
    @Getter
    BattlePassSettings battlePassSettings;

    @Getter
    BattlePassBuyModal buyModal;
    @Getter
    BattlePassGiftModal giftModal;
    @Getter
    BattlePassSkipLevelModal skipLevelModal;

    @Getter
    BattlePassHeader header;
    BattlePassRewardBlock rewardBlock;
    BattlePassMissionBlock missionBlock;

    Container blockContainer;

    @Setter
    @NonFinal
    float modalBlur;

    public BattlePassMenu(MenuManager menuManager,
                          BattlePassMenuManager battlePassMenuManager,
                          BattlePassSettings battlePassSettings) {
        super(new VerticalLayout(), menuManager);
        this.battlePassMenuManager = battlePassMenuManager;
        this.battlePassSettings = battlePassSettings;

        buyModal = new BattlePassBuyModal(this);
        giftModal = new BattlePassGiftModal(this);
        skipLevelModal = new BattlePassSkipLevelModal(this);

        header = new BattlePassHeader(this);
        rewardBlock = new BattlePassRewardBlock(this);
        missionBlock = new BattlePassMissionBlock(this);

        blockContainer = new Container()
                .addChild(rewardBlock, missionBlock);

        initTabs();

        getRootElement()
                .setSpacing(14)
                .addChild(header, blockContainer);

        setModalAlpha(0.62);
        registerEvent(PostRenderEvent.class, event ->
                Enginex.getBlurRender().draw(
                        getSize(),
                        new V3(0, 1), new V3(1, 0),
                        modalBlur,
                        0,
                        false, false, false, false
                )
        );

        addModal(buyModal);
        addModal(giftModal);
        addModal(skipLevelModal);
    }

    private void initTabs() {
        val tabs = new Tabs("Боевой пропуск", "Задания")
                .setMaxSizeX(300)
                .setPos(new V3(0, 16))
                .setOriginAndAlign(Relative.TOP);
        tabs.registerEvent(TabsUpdateEvent.class, event -> selectTab(event.getIndex()));

        addChild(tabs);
        updateResize(tabs, false);
        selectTab(0);
    }

    private void setHeaderWidth(double width, boolean collapse) {
        if (collapse) {
            header.changeButtonSize("buy-premium-button", "\uE3EB");
            header.changeButtonSize("gift-premium-button", "\uE0B6");
            header.changeButtonSize("skip-level-button", "\uE430");
        } else {
            header.changeButtonSize("buy-premium-button", "Купить");
            header.changeButtonSize("gift-premium-button", "Подарить");
            header.changeButtonSize("skip-level-button", "Пропустить уровни");
        }

        val progressBar = header.getProgressBar();
        val textContainer = header.getTextContainer();
        val originalWidth = progressBar.getSize().getX();
        val headerWidth = header.getWidth() - originalWidth;
        val targetWidth = width - headerWidth;

        Animation.play(
                progressBar,
                "size",
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> {
                    val x = MathUtil.calculateDifference(originalWidth, targetWidth, progress);
                    progressBar.setSizeX(x);
                    textContainer.setSizeX(x);
                    blockContainer.setSizeX(headerWidth + x);
                }
        );
    }

    private void selectTab(int index) {
        val y = Math.max(rewardBlock.getSize().getY(), missionBlock.getSize().getY());
        blockContainer.setSizeY(y);

        if (index == 0) {
            setHeaderWidth(rewardBlock.getSize().getX(), false);
            rewardBlock.setEnabled(true);
            missionBlock.setEnabled(false);
        } else if (index == 1) {
            setHeaderWidth(missionBlock.getSize().getX(), true);
            rewardBlock.setEnabled(false);
            missionBlock.setEnabled(true);
        }
    }

    @Override
    public void open() {
        rewardBlock.update();
        missionBlock.update();
        super.open();
    }

}
