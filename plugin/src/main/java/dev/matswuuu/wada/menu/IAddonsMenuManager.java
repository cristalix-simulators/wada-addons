package dev.matswuuu.wada.menu;

import dev.matswuuu.wada.menu.battlepass.IBattlePassMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;
import org.jetbrains.annotations.ApiStatus;

public interface IAddonsMenuManager {

    IDonateMenuModule getDonateMenu();

    @ApiStatus.ScheduledForRemoval
    @Deprecated
    IBattlePassMenuModule getBattlePassMenu();

    ITutorialMenuModule getTutorialMenu();

}
