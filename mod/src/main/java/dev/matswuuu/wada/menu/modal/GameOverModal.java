package dev.matswuuu.wada.menu.modal;

import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

/**
 * Модальное окно окончания партии: заголовок, подпись и кнопка действия
 */
@Getter
public class GameOverModal extends GuiModal {

    private static final double ANIMATION_DURATION = 0.26D;
    private static final String DEFAULT_BUTTON_TEXT = "Заново";

    private final Text titleText;
    private final Text subtitleText;

    @Getter(lombok.AccessLevel.NONE)
    private final Button actionButton;

    private Runnable action;
    private boolean shown;

    public GameOverModal() {
        titleText = new Text()
                .setOriginAndAlign(Relative.CENTER)
                .setScale(1.7D);
        subtitleText = new Text()
                .setOriginAndAlign(Relative.CENTER)
                .setScale(1.1D);

        actionButton = new Button(DEFAULT_BUTTON_TEXT, ButtonColor.GREEN)
                .setSize(new V3(140, 44));
        actionButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            Runnable pendingAction = action;
            hide();
            if (pendingAction != null) {
                pendingAction.run();
            }
        });

        VerticalLayout root = new VerticalLayout()
                .setInset(28)
                .setSpacing(18)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, subtitleText, actionButton);
        addChild(root);

        setCloseOnEsc(false);
        setOpenAnimation(ANIMATION_DURATION, (modal, progress) ->
                root.setScale(0.5D + 0.5D * progress));
        setCloseAnimation(ANIMATION_DURATION, (modal, progress) ->
                root.setScale(1.0D - 0.5D * progress));
    }

    /**
     * Показывает окно со стандартной кнопкой «Заново»
     */
    public void show(String title, String subtitle, Runnable restartAction) {
        show(title, subtitle, DEFAULT_BUTTON_TEXT, restartAction);
    }

    /**
     * Показывает окно с произвольным текстом и действием кнопки
     */
    public void show(String title, String subtitle, String buttonText, Runnable buttonAction) {
        boolean wasShown = shown;
        shown = true;
        this.action = buttonAction;

        titleText.setValue(title);
        subtitleText.setValue(subtitle);
        actionButton.getTextElement().setValue(buttonText);

        if (!wasShown) {
            open();
        }
    }

    /**
     * Скрывает окно, если оно открыто
     */
    public void hide() {
        if (!shown) {
            return;
        }
        shown = false;
        close();
    }

}
