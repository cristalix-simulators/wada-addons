package dev.matswuuu.wada.menu.data;

import dev.matswuuu.wada.menu.MenuManager;
import dev.xdark.clientapi.gui.Screen;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import lombok.Getter;

@Getter
public abstract class AbstractMenu<T extends AbstractElement<T>> extends GuiScreenResize<T> {

    private final MenuManager menuManager;

    protected AbstractMenu(T rootElement, MenuManager menuManager) {
        super(rootElement);
        this.menuManager = menuManager;
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == 1) {
            getMenuManager().clearMenuStack();
        }

        super.keyTyped(screen, c, code);
    }

}
