package dev.matswuuu.wada.menu.tictactoe.data;

public enum TicTacToeDifficulty {

    /**
     * Бот ставит метки в случайные клетки
     */
    EASY,

    /**
     * Бот выигрывает и блокирует выигрышные ходы, иначе играет случайно
     */
    MEDIUM,

    /**
     * Непобедимый бот - минимакс с альфа-бета отсечением
     */
    HARD

}
