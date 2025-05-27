package dev.matswuuu.wada.menu.battlepass.element;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.util.TimeFormatter;
import dev.matswuuu.wada.util.WadaUtil;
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
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.checker.units.qual.A;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassHeader extends HorizontalLayout {

    BattlePassMenu battlePassMenu;

    Text levelText;
    Text endDateText;
    Text experienceText;

    HorizontalLayout buttonLayout;

    @Getter
    ProgressBar progressBar;
    @Getter
    Container textContainer;

    public BattlePassHeader(BattlePassMenu menu) {
        this.battlePassMenu = menu;

        levelText = new Text()
                .setScale(1.32)
                .setOriginAndAlign(Relative.CENTER);
        val levelCarved = new CarvedRectangle()
                .setCarveCorners(true, false, false, true)
                .setSize(new V3(224, 68))
                .setColor(Palette.GRAY_DARK_62)
                .setOutlineColor(Palette.GRAY_28)
                .addChild(levelText);

        val buyPremiumButton = new Button()
                .setButtonColor(ButtonColor.ORANGE)
                .setId("buy-premium-button")
                .setOriginAndAlign(Relative.RIGHT);
        buyPremiumButton.registerEvent(ButtonLeftActionEvent.class, event -> menu.getBuyModal().open());
        val giftPremiumButton = new Button()
                .setButtonColor(ButtonColor.GREEN)
                .setId("gift-premium-button")
                .setOriginAndAlign(Relative.RIGHT);
        giftPremiumButton.registerEvent(ButtonLeftActionEvent.class, event -> menu.getGiftModal().open());
        val skipLevelButton = new Button()
                .setId("skip-level-button")
                .setOriginAndAlign(Relative.RIGHT);
        skipLevelButton.registerEvent(ButtonLeftActionEvent.class, event -> menu.getSkipLevelModal().open());
        buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(buyPremiumButton, giftPremiumButton, skipLevelButton);

        progressBar = new ProgressBar()
                .setCarveSize(2)
                .setProgress(0.5)
                .setSize(new V3(1180, 10));
        progressBar.getBar()
                .setSizeY(16)
                .setColor(Palette.BLUE);

        endDateText = new Text()
                .setOriginAndAlign(Relative.TOP_LEFT);
        experienceText = new Text()
                .setOriginAndAlign(Relative.TOP_RIGHT);
        textContainer = new Container()
                .setSize(new V3(1180, 22))
                .addChild(endDateText, experienceText);

        val mid = new VerticalLayout()
                .setSpacing(8)
                .addChild(textContainer, progressBar);

        val rightBlock = new HorizontalLayout()
                .setInset(14)
                .setSpacing(14)
                .addChild(mid, buttonLayout);

        setColor(Palette.GRAY_DARK_62);
        setOutlineColor(Palette.GRAY_28);
        addChild(levelCarved, rightBlock);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PreTickEvent.class, event -> {
            val data = battlePassMenu.getBattlePassMenuManager().getBattlePassData();
            val battlePassSettings = battlePassMenu.getBattlePassSettings();
            val level = data.getLevel();

            levelText.setValue("Уровень " + level);

            val left = battlePassSettings.getEndDate() - System.currentTimeMillis();
            val formatted = TimeFormatter.ofMilliseconds(left)
                    .with(TimeFormatter.TimeField.DAY)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .get("§7Конец сезона через: §a");
            endDateText.setValue(formatted);

            val xp = data.getExperience();
            val required = battlePassSettings.getLevels().get(level - 1).getRequiredExperience();
            experienceText.setValue(String.format("§7Опыт §r%s§7/§r%s", WadaUtil.format(xp), WadaUtil.format(required)));

            progressBar.setProgress((double) xp / required);
        });
    }

    @SuppressWarnings("unchecked")
    public void changeButtonSize(String id, String text) {
        val button = getElementById(id, AbstractButton.class);
        button.setText(text);

        val x = 32 + button.getTextElement().getSize().getX();
        SimpleAnimation.playSize(
                button,
                new V3(x, button.getSize().getY()),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION
        );
    }

    public double getWidth() {
        val xWithoutButtons = getSize().getX() - buttonLayout.getSize().getX();
        val children = buttonLayout.getChildren();
        val buttonsX = children.stream()
                .filter(child -> child instanceof AbstractButton)
                .mapToDouble(button -> 32 + ((AbstractButton<?>) button).getTextElement().getSize().getX())
                .sum();
        return xWithoutButtons + buttonsX + (children.size() - 1) * buttonLayout.getSpacing();
    }

}
