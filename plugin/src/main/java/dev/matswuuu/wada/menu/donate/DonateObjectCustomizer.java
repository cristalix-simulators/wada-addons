package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.menu.donate.data.DonateObject;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface DonateObjectCustomizer {

    /**
     * @param player Игрок, который открывает меню
     * @param donateObject DonateItemData / SpecialItemData / BannerData
     * @return true - если объект был изменен и должен быть обновлен, false otherwise
     */
    boolean customize(Player player, DonateObject donateObject);

}
