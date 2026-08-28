package dev.matswuuu.wada.menu.tictactoe.element;

import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeMark;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;

@Getter
public class CellElement extends AbstractButton<CellElement> {

    private final int x;
    private final int y;

    @Getter(AccessLevel.NONE)
    private final TicTacToeSettings settings;

    @Getter(AccessLevel.NONE)
    private final Text markText;

    public CellElement(int x, int y, double size, double textScale, TicTacToeSettings settings) {
        super(ButtonColor.GRAY.withDefaultColor(new Color(settings.getCellColor())));
        this.x = x;
        this.y = y;
        this.settings = settings;

        setSize(new V3(size, size));
        setCarveCorners(true, true, true, true);

        this.markText = new Text()
                .setScale(textScale)
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(false);
        addChild(this.markText);
    }

    /**
     * Обновляет метку клетки
     */
    public void setMark(int markCode) {
        if (markCode == TicTacToeMark.EMPTY) {
            markText.setEnabled(false);
            return;
        }

        boolean isPlayer = markCode == TicTacToeMark.PLAYER;
        int color = isPlayer ? settings.getXMarkColor() : settings.getOMarkColor();
        markText.setValue(isPlayer ? "X" : "O");
        markText.setColor(new Color(color));
        markText.setEnabled(true);
    }

}
