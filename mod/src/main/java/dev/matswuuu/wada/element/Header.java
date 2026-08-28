package dev.matswuuu.wada.element;

import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

public class Header extends Container {

    private final static int SPACING = 8;
    @Getter
    private final CarvedRectangle backgroundCarved;
    @Getter
    private final AbstractButton<?> backButton;
    @Getter
    private final AbstractButton<?> closeButton;

    public Header(String title) {
        Text titleText = new Text(title)
                .setPos(new V3(14, 0))
                .setOriginAndAlign(Relative.LEFT);

        this.backgroundCarved = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .addChild(titleText);
        this.backButton = backButton()
                .setEnabled(false);
        this.closeButton = closeButton();

        setSize(new V3(0, 38));

        HorizontalLayout layout = new HorizontalLayout()
                .setSpacing(SPACING)
                .addChild(backButton, backgroundCarved, closeButton);
        addChild(layout);
    }

    public Header(String title, AbstractGuiScreen screen) {
        this(title);
        closeButton.registerEvent(ButtonLeftActionEvent.class, event -> screen.close());
    }

    public Header(String title, GuiModal modal) {
        this(title);
        closeButton.registerEvent(ButtonLeftActionEvent.class, event -> modal.close());
    }

    private AbstractButton<?> backButton() {
        AbstractButton<?> button = new Button("\uE40C")
                .setButtonColor(ButtonColor.BLUE)
                .setSize(new V3(38, 38));
        button.getTextElement()
                .setPos(new V3(2, 0));
//        button.registerEvent(ButtonLeftActionEvent.class, event -> MenuManager.get().popAndOpen());
        return button;
    }

    private AbstractButton<?> closeButton() {
        AbstractButton<?> button = new Button("\uE0EC")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(38, 38));
        button.getTextElement()
                .setPos(new V3(2, 0));
        return button;
    }

    @Override
    public Container setSize(V3 size) {
        double comebackSize = backButton.isEnabled() ? 38 + SPACING : 0;
        double closeSize = closeButton.isEnabled() ? 38 + SPACING : 0;
        backgroundCarved.setSize(size.subtract(new V3(comebackSize + closeSize, 0)));
        return super.setSize(size);
    }

    public void setBackEnabled(boolean enabled) {
        backButton.setEnabled(enabled);
        setSize(getSize());
    }

}
