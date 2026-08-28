package dev.matswuuu.wada.menu.battlepass;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.ScheduledForRemoval
@Deprecated
public interface BattlePassInfoProvider {

    default String getBuyModalText(Player player) {
        return "";
    }

    default String getGiftModalText(Player player) {
        return "";
    }

    default String getSkipLevelModalText(Player player, int levels) {
        return "";
    }

}
