package dev.matswuuu.wada.menu.checkers.element;

import dev.matswuuu.wada.menu.checkers.data.CheckersSettings;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

public class PieceElement extends CarvedRectangle {

    public PieceElement(int piece, double x, double y, double size, CheckersSettings settings) {
        setPos(new V3(x, y));
        setSize(new V3(size, size));
        setCarveCorners(true, true, true, true);
        setCarveSize(size / 2D);
        setOutline(1.5D);

        boolean white = piece > 0;
        int pieceColor = white ? settings.getWhitePieceColor() : settings.getBlackPieceColor();
        setColor(new Color(pieceColor));

        if (Math.abs(piece) == 2) {
            double dotSize = size * 0.42D;
            int dotColor = white ? settings.getWhiteKingDotColor() : settings.getBlackKingDotColor();
            CarvedRectangle kingDot = new CarvedRectangle()
                    .setSize(new V3(dotSize, dotSize))
                    .setOriginAndAlign(Relative.CENTER)
                    .setCarveCorners(true, true, true, true)
                    .setCarveSize(dotSize / 2D)
                    .setOutline(0)
                    .setColor(new Color(dotColor));
            addChild(kingDot);
        }
    }

}
