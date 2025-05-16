package dev.matswuuu.wada.menu.data;

import dev.matswuuu.wada.menu.MenuManager;
import dev.xdark.clientapi.gui.Screen;
import lombok.Generated;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.i18n.I18n;

import java.util.Deque;
import java.util.UUID;

public abstract class AbstractMenu<T extends AbstractElement<T>> extends GuiScreenResize<T> {

    private final UUID menuId = UUID.randomUUID();
    private final MenuManager menuManager;
    private final Button backButton;

    protected AbstractMenu(T rootElement, MenuManager menuManager) {
        super(rootElement);
        this.menuManager = menuManager;
        this.backButton = new Button();
        this.backButton.setText(I18n.of("general.back", "\ue40c "));
        this.backButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            Deque<AbstractMenu> menuStack = this.menuManager.getMenuStack();
            if (!menuStack.isEmpty()) {
                menuStack.pop();
                if (!menuStack.isEmpty()) {
                    menuStack.peek().openMenu();
                }
            }
        });
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == 1) {
            this.getMenuManager().clearMenuStack();
        }

        super.keyTyped(screen, c, code);
    }

    public void openMenu() {
        Deque<AbstractMenu> stackMenu = this.getMenuManager().getMenuStack();
        this.rootRemoveChild(this.backButton);
        if (stackMenu.size() > 1) {
            this.rootAddChild(this.backButton);
        }

        this.open();
    }

    @Generated
    public MenuManager getMenuManager() {
        return this.menuManager;
    }

}
