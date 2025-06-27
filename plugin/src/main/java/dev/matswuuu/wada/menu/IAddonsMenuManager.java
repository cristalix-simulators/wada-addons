package dev.matswuuu.wada.menu;

import dev.matswuuu.wada.menu.battlepass.IBattlePassMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;
import ru.cristalix.wada.module.IModule;

public interface IAddonsMenuManager extends IModule {

    IDonateMenuModule getDonateMenu();

    IBattlePassMenuModule getBattlePassMenu();

    ITutorialMenuModule getTutorialMenu();

}
