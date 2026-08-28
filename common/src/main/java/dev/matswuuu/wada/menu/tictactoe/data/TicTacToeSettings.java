package dev.matswuuu.wada.menu.tictactoe.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicTacToeSettings {

    private String title = "Крестики-нолики";
    private int gridSize = 3;
    private int winLength = 3;
    private TicTacToeDifficulty difficulty = TicTacToeDifficulty.HARD;

    /**
     * Бесконечный режим: ничьих нет, игра длится до победы одного из игроков.
     * У каждого игрока на поле максимум winLength меток - при превышении лимита
     * самая старая метка игрока исчезает
     */
    private boolean endless = false;

    /**
     * Цвет текста в шапке и статусных подписях
     */
    private int textColor = 0x776E65;

    /**
     * Цвет клетки поля и меток игроков
     */
    private int cellColor = 0xEEE4DA;
    private int xMarkColor = 0xE53935;
    private int oMarkColor = 0x1E88E5;

}
