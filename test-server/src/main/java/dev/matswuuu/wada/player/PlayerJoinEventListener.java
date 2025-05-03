package dev.matswuuu.wada.player;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.paper.Main;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    GameWorldService gameWorldService;
    SchedulerService schedulerService;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var spawn = gameWorldService.getGameWorld("lobby").getSpawnLocation();
        schedulerService.runTaskLater(() -> event.getPlayer().teleport(spawn), 1);
    }

}
