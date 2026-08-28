package dev.matswuuu.wada.menu.game2048.element;

import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

public class TileElement extends CarvedRectangle {

    private static final double EMPTY_ALPHA = 0.35D;

    public TileElement(int value, double size, Game2048Settings settings) {
        setSize(new V3(size, size));
        setCarveCorners(true, true, true, true);

        Text text = new Text(value > 0 ? String.valueOf(value) : "")
                .setOriginAndAlign(Relative.CENTER)
                .setScale(getTextScale(value));

        if (value <= 0) {
            setColor(new Color(settings.getEmptyTileColor(), EMPTY_ALPHA));
            text.setEnabled(false);
        } else {
            setColor(getTileColor(value, settings));
            text.setColor(getTextColor(value, settings));
            if (value >= 10000) {
                text.setScale(getTextScale(value) * 0.85D);
            }
        }

        addChild(text);
    }

    private static Color getTileColor(int value, Game2048Settings settings) {
        val colors = settings.getTileColors();
        if (colors.containsKey(value)) {
            return new Color(colors.get(value));
        }
        int maxKey = 0;
        for (val key : colors.keySet()) {
            maxKey = Math.max(maxKey, key);
        }
        return value > maxKey ? new Color(settings.getOverMaxTileColor())
                : new Color(settings.getEmptyTileColor(), EMPTY_ALPHA);
    }

    private static Color getTextColor(int value, Game2048Settings settings) {
        return value <= 4 ? new Color(settings.getDarkTextColor())
                : new Color(settings.getLightTextColor());
    }

    private static double getTextScale(int value) {
        int digits = String.valueOf(Math.max(value, 1)).length();
        switch (digits) {
            case 1:
            case 2:
                return 2.0D;
            case 3:
                return 1.6D;
            default:
                return 1.3D;
        }
    }

}
