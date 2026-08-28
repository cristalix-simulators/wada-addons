package dev.matswuuu.wada.menu;

import dev.matswuuu.wada.menu.battlepass.IBattlePassMenuModule;
import dev.matswuuu.wada.menu.checkers.ICheckersMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.game2048.IGame2048MenuModule;
import dev.matswuuu.wada.menu.gamechess.IGameChessMenuModule;
import dev.matswuuu.wada.menu.minesweeper.IMinesweeperMenuModule;
import dev.matswuuu.wada.menu.pacman.IPacmanMenuModule;
import dev.matswuuu.wada.menu.stacktower.IStackTowerMenuModule;
import dev.matswuuu.wada.menu.tictactoe.ITicTacToeMenuModule;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;
import org.jetbrains.annotations.ApiStatus;

public interface IAddonsMenuManager {

    IDonateMenuModule getDonateMenu();

    @ApiStatus.ScheduledForRemoval
    @Deprecated
    IBattlePassMenuModule getBattlePassMenu();

    ITutorialMenuModule getTutorialMenu();

    IGame2048MenuModule getGame2048Menu();

    ICheckersMenuModule getCheckersMenu();

    IMinesweeperMenuModule getMinesweeperMenu();

    IGameChessMenuModule getGameChessMenu();

    ITicTacToeMenuModule getTicTacToeMenu();

    IPacmanMenuModule getPacmanMenu();

    IStackTowerMenuModule getStackTowerMenu();

}
