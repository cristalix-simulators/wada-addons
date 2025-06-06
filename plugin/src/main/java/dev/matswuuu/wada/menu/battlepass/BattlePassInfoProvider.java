package dev.matswuuu.wada.menu.battlepass;

import org.bukkit.entity.Player;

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
