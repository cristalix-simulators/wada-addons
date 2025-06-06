package dev.matswuuu.wada.menu.battlepass.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.I18n;
import org.springframework.stereotype.Component;

@Component
public class PlayerGetSkipLevelInfoBattlePassEventListener
        implements BukkitEventListener<PlayerGetSkipLevelInfoBattlePassEvent> {

    @Override
    public void onEvent(PlayerGetSkipLevelInfoBattlePassEvent event) {
        var levels = event.getLevels();
        var originalPrice = 155 * levels;
        var price = 155 * levels;
        var discount = 0;

        var text = I18n.of("beeswarm.battle-pass.menu.skip-level-modal.info-text", levels, originalPrice, discount, price);
        event.setText(text);
    }

}