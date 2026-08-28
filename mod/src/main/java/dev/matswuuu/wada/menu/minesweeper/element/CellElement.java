package dev.matswuuu.wada.menu.minesweeper.element;

import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.event.input.MouseRightClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
public class CellElement extends CarvedRectangle {

    final int x;
    final int y;

    @Getter(AccessLevel.NONE)
    private final MinesweeperSettings settings;

    @Getter(AccessLevel.NONE)
    final Text numberText;
    @Getter(AccessLevel.NONE)
    final Text flagFallbackText;
    @Getter(AccessLevel.NONE)
    final Text mineFallbackText;
    @Getter(AccessLevel.NONE)
    final Image markerImage;

    final String flagImage;
    final String mineImage;

    public CellElement(int x, int y, double posX, double posY, double size,
                       String flagImage, String mineImage,
                       MinesweeperSettings settings, CellCallback callback) {
        this.x = x;
        this.y = y;
        this.flagImage = flagImage;
        this.mineImage = mineImage;
        this.settings = settings;

        setPos(new V3(posX, posY));
        setSize(new V3(size, size));
        setCarveCorners(true, true, true, true);
        setColor(new Color(settings.getHiddenCellColor()));
        setInteractive(true);

        double markerSize = size * 0.62D;
        markerImage = new Image()
                .setSize(new V3(markerSize, markerSize))
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(false);
        if (flagImage != null && mineImage != null) {
            ImageUtil.setTexture(markerImage, flagImage);
        }

        double textScale = getTextScale(size);
        numberText = new Text()
                .setOriginAndAlign(Relative.CENTER)
                .setScale(textScale)
                .setEnabled(false);
        flagFallbackText = new Text("F")
                .setOriginAndAlign(Relative.CENTER)
                .setScale(textScale)
                .setColor(new Color(settings.getFlagTextColor()))
                .setEnabled(false);
        mineFallbackText = new Text("*")
                .setOriginAndAlign(Relative.CENTER)
                .setScale(textScale)
                .setColor(new Color(settings.getCellTextColor()))
                .setEnabled(false);

        addChild(markerImage, numberText, flagFallbackText, mineFallbackText);

        registerEvent(MouseLeftClickEvent.class, event -> callback.onReveal(x, y));
        registerEvent(MouseRightClickEvent.class, event -> callback.onToggleFlag(x, y));
    }

    public void showHidden() {
        setColor(new Color(settings.getHiddenCellColor()));
        setOutline(2);
        numberText.setEnabled(false);
        markerImage.setEnabled(false);
        flagFallbackText.setEnabled(false);
        mineFallbackText.setEnabled(false);
    }

    public void showFlagged() {
        showHidden();
        if (flagImage != null) {
            ImageUtil.setTexture(markerImage, flagImage);
            markerImage.setEnabled(true);
        } else {
            flagFallbackText.setEnabled(true);
        }
    }

    public void showWrongFlag() {
        showHidden();
        if (flagImage != null) {
            ImageUtil.setTexture(markerImage, flagImage);
            markerImage.setEnabled(true);
            markerImage.setAlpha(0.45F);
        } else {
            flagFallbackText.setValue("x");
            flagFallbackText.setColor(new Color(settings.getWrongFlagTextColor()));
            flagFallbackText.setEnabled(true);
        }
    }

    public void showRevealed(int adjacentMines) {
        setColor(new Color(settings.getRevealedCellColor()));
        setOutline(0);
        markerImage.setEnabled(false);
        flagFallbackText.setEnabled(false);
        mineFallbackText.setEnabled(false);

        if (adjacentMines > 0) {
            int[] numberColors = settings.getNumberColors();
            int color = numberColors[Math.min(adjacentMines, numberColors.length) - 1];
            numberText.setValue(String.valueOf(adjacentMines));
            numberText.setColor(new Color(color));
            numberText.setEnabled(true);
        }
    }

    public void showMine() {
        setColor(new Color(settings.getMineCellColor()));
        setOutline(0);
        numberText.setEnabled(false);
        flagFallbackText.setEnabled(false);
        if (mineImage != null) {
            ImageUtil.setTexture(markerImage, mineImage);
            markerImage.setEnabled(true);
        } else {
            mineFallbackText.setEnabled(true);
        }
    }

    private static double getTextScale(double cellSize) {
        double scale = cellSize / 30.0D;
        return Math.max(1.0D, Math.min(scale, 2.4D));
    }

    public interface CellCallback {

        void onReveal(int x, int y);

        void onToggleFlag(int x, int y);

    }

}
