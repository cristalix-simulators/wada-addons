package dev.matswuuu.wada.menu.game2048;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.event.game2048.PlayerGameOver2048Event;
import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class Game2048MenuTest implements Listener {

    public void init() {
        Game2048Settings settings = new Game2048Settings();
        WadaAddons.get().getMenuManager().getGame2048Menu().setSettings(settings);

        WadaAddons.registerBukkitEvents(this);
    }

    @EventHandler
    public void onGameOver(PlayerGameOver2048Event event) {
        System.out.println("[Game2048] " + event.getPlayer().getName()
                + " finished with score " + event.getScore()
                + ", max tile " + event.getMaxTile()
                + ", win: " + event.isWin());
    }

}
