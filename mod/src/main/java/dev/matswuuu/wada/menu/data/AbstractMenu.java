package dev.matswuuu.wada.menu.data;

import dev.matswuuu.wada.menu.MenuManager;
import dev.xdark.clientapi.game.Minecraft;
import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.render.ScaledResolution;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.math.V3;
import lombok.*;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.i18n.I18n;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Deque;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractMenu<T extends AbstractElement<T>> extends GuiScreenResize<T> {

    MenuManager menuManager;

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
