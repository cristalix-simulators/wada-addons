package dev.matswuuu.wada.menu.data;

import dev.matswuuu.wada.menu.MenuManager;
import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.render.ScaledResolution;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.V3;
import lombok.Generated;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.i18n.I18n;
import lombok.Getter;
import lombok.val;
import lombok.var;

import java.math.BigDecimal;
import java.util.Deque;
import java.util.UUID;

public abstract class AbstractMenu<T extends AbstractElement<T>> extends GuiScreenResize<T> {

    private final UUID menuId = UUID.randomUUID();
    private final MenuManager menuManager;
//    private final Button backButton;

    protected AbstractMenu(T rootElement, MenuManager menuManager) {
        super(rootElement);
        this.menuManager = menuManager;

//        this.backButton = new Button();
//        this.backButton.setText(I18n.of("general.back", "\ue40c "));
//        this.backButton.registerEvent(ButtonLeftActionEvent.class, event -> {
//            Deque<AbstractMenu> menuStack = this.menuManager.getMenuStack();
//            if (!menuStack.isEmpty()) {
//                menuStack.pop();
//                if (!menuStack.isEmpty()) {
//                    menuStack.peek().openMenu();
//                }
//            }
//        });
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == 1) {
            this.getMenuManager().clearMenuStack();
        }

        super.keyTyped(screen, c, code);
    }

    public void openMenu() {
//        Deque<AbstractMenu> stackMenu = this.getMenuManager().getMenuStack();
//        this.rootRemoveChild(this.backButton);
//        if (stackMenu.size() > 1) {
//            this.rootAddChild(this.backButton);
//        }

        this.open();
    }

    @Generated
    public MenuManager getMenuManager() {
        return this.menuManager;
    }

    @Getter
    private double scaleGui = 1;
    @Getter
    private double scaleModal = 1;

    @Override
    public V3 getScale() {
        val resolution = Enginex.getClientApi().resolution();
        val scaleFactor = resolution.getScaleFactor();

        double scale;
        if (scaleFactor == 1) {
            scale = scaleGui * (scaleFactor * 2.0);
        } else if (scaleFactor == 2) {
            scale = scaleGui;
        } else {
            scale = scaleGui / (0.5 * scaleFactor);
        }

        return new V3(scale, scale);
    }

    @Override
    public void updateResize(AbstractElement<?> abstractElement, boolean modal) {
        ScaledResolution resolution = Enginex.getClientApi().resolution();

        val factor = resolution.getScaleFactor();

        val windowX = resolution.getScaledWidth_double();
        val windowY = resolution.getScaledHeight_double();

        val scaledWindowX = windowX * factor / 2.0;
        val scaledWindowY = windowY * factor / 2.0;

        var windowScale = 1.0;

        val defaultWindowY = 1080.0;
        val displayModeY = Enginex.getMinecraft().getDisplayHeight();
        if (displayModeY > defaultWindowY) windowScale = displayModeY / defaultWindowY;

        V3 rootSize = abstractElement.getSize();

        val rootX = rootSize.getX() / 2;
        val rootY = rootSize.getY() / 2;

        val rootSizeX = (rootX + getSpacingX() * 2) * windowScale;
        val rootSizeY = (rootY + getSpacingY() * 2) * windowScale;

        val outRootOnWindowX = scaledWindowX - rootSizeX < 0;
        val outRootOnWindowY = scaledWindowY - rootSizeY < 0;

        val percentX = scaledWindowX / rootSizeX;
        val percentY = scaledWindowY / rootSizeY;

        var scaleTotal = (factor <= 1 ? 0.5 : (factor > 2 ? 0.5 * factor : 1.0)) / factor;
        scaleTotal *= windowScale;

        val scaleOutX = scaleTotal * percentX;
        val scaleOutY = scaleTotal * percentY;

        if (outRootOnWindowX || outRootOnWindowY) scaleTotal = Math.min(scaleOutX, scaleOutY);
        if (scaleTotal <= 0.0) scaleTotal = 0.1;

        scaleTotal = adjustLastDigit(scaleTotal);

        abstractElement.setScale(new V3(scaleTotal, scaleTotal, 1));
        if (modal) {
            this.scaleModal = scaleTotal;
        } else {
            this.scaleGui = scaleTotal;
        }

        setSize(new V3(scaledWindowX, scaledWindowY));

        double scale = 2.0 / factor;
        setScale(new V3(scale, scale, 1));
    }

    private static double adjustLastDigit(double number) {
        BigDecimal bd = new BigDecimal(Double.toString(number));
        String[] parts = bd.toPlainString().split("\\.");

        if (parts.length < 2) {
            return number;
        }

        String integerPart = parts[0];
        String decimalPart = parts[1];

        if (decimalPart.isEmpty()) {
            return number;
        }

        decimalPart = decimalPart.replace("1", "0");
        decimalPart = decimalPart.replace("3", "2");
        decimalPart = decimalPart.replace("5", "4");
        decimalPart = decimalPart.replace("7", "6");
        decimalPart = decimalPart.replace("9", "8");

        String newNumberStr = integerPart + "." + decimalPart;
        return new BigDecimal(newNumberStr).doubleValue();
    }

}
