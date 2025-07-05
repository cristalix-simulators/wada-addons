package dev.matswuuu.wada;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
public class BBmodeltest {

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        NBTUtils.removeKey(player, "bedrockModel2");

        if (!player.getName().equals("matswuuu")) {
            NBTUtils.setString(player, "bedrockModel2", "bedrock/babyoda.model");
        }
    }

}
