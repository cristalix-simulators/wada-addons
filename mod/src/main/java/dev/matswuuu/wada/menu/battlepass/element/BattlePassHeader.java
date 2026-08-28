package dev.matswuuu.wada.menu.battlepass.element;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.util.TimeFormatter;
import dev.matswuuu.wada.util.WadaUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.Getter;
import org.checkerframework.checker.units.qual.A;

public class BattlePassHeader extends HorizontalLayout {

    private final BattlePassMenu battlePassMenu;

    private final Text levelText;
    private final Text endDateText;
    private final Text experienceText;

    @Getter
    private final ProgressBar progressBar;

    public BattlePassHeader(BattlePassMenu menu) {
        this.battlePassMenu = menu;
        BattlePassSettings battlePassSettings = battlePassMenu.getBattlePassSettings();
        boolean enableSkip = battlePassSettings.isEnableLevelSkip();
        boolean enableGift = battlePassSettings.isEnableGift();

        levelText = new Text()
                .setOriginAndAlign(Relative.CENTER);
        CarvedRectangle levelCarved = new CarvedRectangle()
                .setCarveCorners(true, false, false, true)
                .setSize(new V3(140, 62))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(levelText);

        experienceText = new Text()
                .setPos(new V3(0, -8))
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.TOP_LEFT);
        endDateText = new Text()
                .setPos(new V3(0, -8))
                .setOrigin(Relative.BOTTOM_RIGHT)
                .setAlign(Relative.TOP_RIGHT);
        progressBar = new ProgressBar()
                .setCarveSize(2)
                .setProgress(0.5)
                .setSize(new V3(enableSkip ? 658 : 658 + 14 + 240 , 12))
                .setPos(new V3(14, -10))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(experienceText, endDateText);
        progressBar.getBar()
                .setSizeY(16)
                .setColor(Palette.CYAN);

        Button skipLevelButton = new Button("Пропустить уровень")
                .setPos(new V3(-14, 0))
                .setOriginAndAlign(Relative.RIGHT)
                .setEnabled(enableSkip);
        skipLevelButton.registerEvent(ButtonLeftActionEvent.class, event -> menu.getSkipLevelModal().open());

        Mask midMask = new Mask()
                .setSize(new V3(940, 62))
                .addChild(progressBar, skipLevelButton);
        HorizontalLayout leftCarved = new HorizontalLayout()
                .setColor(Palette.GRAY_DARK_62)
                .addChild(levelCarved, midMask);

        Button buyPremiumButton = new Button("Купить")
                .setButtonColor(ButtonColor.ORANGE)
                .setSize(new V3(enableGift ? 102 : 102 + 14 + 126, 38));
        buyPremiumButton.registerEvent(ButtonLeftActionEvent.class, event -> menu.getBuyModal().open());
        Button giftPremiumButton = new Button("Подарить")
                .setButtonColor(ButtonColor.GREEN)
                .setEnabled(enableGift);
        giftPremiumButton.registerEvent(ButtonLeftActionEvent.class, event -> menu.getGiftModal().open());
        HorizontalLayout buttonLayout = new HorizontalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(buyPremiumButton, giftPremiumButton);

        Text vipTitleText = new Text("Подписка")
                .setOriginAndAlign(Relative.CENTER);
        CarvedRectangle vipTitleCarved = new CarvedRectangle()
                .setCarveCorners(true, false, false, true)
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(150, 62))
                .addChild(vipTitleText);
        CarvedRectangle vipCarved = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(422, 62))
                .addChild(vipTitleCarved, buttonLayout);

        HorizontalLayout rightBlock = new HorizontalLayout()
                .setSpacing(14)
                .addChild(leftCarved, vipCarved);

        addChild(rightBlock);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PreTickEvent.class, event -> {
            BattlePassData data = battlePassMenu.getBattlePassMenuManager().getBattlePassData();
            BattlePassSettings battlePassSettings = battlePassMenu.getBattlePassSettings();
            int level = data.getLevel();

            levelText.setValue("Уровень " + level);

            long left = battlePassSettings.getEndDate() - System.currentTimeMillis();
            if (left > 0) {
                String formatted = TimeFormatter.ofMilliseconds(left)
                        .with(TimeFormatter.TimeField.DAY)
                        .with(TimeFormatter.TimeField.HOUR)
                        .with(TimeFormatter.TimeField.MINUTE)
                        .get("§7Конец сезона через: §a");
                endDateText.setValue(formatted);
            } else {
                endDateText.setValue("");
            }

            int xp = data.getExperience();
            int required = battlePassSettings.getLevels().get(level - 1).getRequiredExperience();
            experienceText.setValue(String.format("§7Опыт §r%s§7/§r%s", WadaUtil.format(xp), WadaUtil.format(required)));

            progressBar.setProgress((double) xp / required);
        });
    }

}
