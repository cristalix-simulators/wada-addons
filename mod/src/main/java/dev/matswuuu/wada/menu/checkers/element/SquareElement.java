package dev.matswuuu.wada.menu.checkers.element;

import dev.matswuuu.wada.menu.checkers.data.CheckersSettings;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.carved.CarvedRectangle;

public class SquareElement extends CarvedRectangle {

    public SquareElement(boolean dark, CheckersSettings settings) {
        setCarveCorners(true, true, true, true);
        setCarveSize(4);
        setOutline(0);
        setColor(new Color(dark ? settings.getDarkSquareColor() : settings.getLightSquareColor()));
    }

}
