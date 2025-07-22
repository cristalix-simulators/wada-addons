package dev.matswuuu.wada.menu;

import dev.matswuuu.wada.menu.battlepass.IBattlePassMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;

public interface IAddonsMenuManager {

    IDonateMenuModule getDonateMenu();

    IBattlePassMenuModule getBattlePassMenu();

    ITutorialMenuModule getTutorialMenu();

}
