package dev.matswuuu.wada.menu;

import dev.matswuuu.wada.menu.battlepass.IBattlePassMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;
import gg.cristalix.wada.component.IComponent;

public interface IAddonsMenuManager extends IComponent {

    IDonateMenuModule getDonateMenu();

    IBattlePassMenuModule getBattlePassMenu();

    ITutorialMenuModule getTutorialMenu();

}
