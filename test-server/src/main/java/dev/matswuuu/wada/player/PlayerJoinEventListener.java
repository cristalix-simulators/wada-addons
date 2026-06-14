package dev.matswuuu.wada.player;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.cristalix.wada.component.multichat.event.PlayerMultiChatEvent;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.BukkitCorePlugin;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.util.UtilWorld;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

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


            World world1 = UtilWorld.createWorld(null, "aaaaaaaaa");
            try {
                pasteBlocksFromJson(world1, Bukkit.getWorldContainer().toPath().resolve("a.json"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            player.teleport(world1.getSpawnLocation());
        }, 1);

        if (player.getName().equals("matswuuu")) {
            IPermissionService.get().getPermissionContext(player.getUniqueId()).thenAccept(context -> {
                context.getPermissions().add("*");
            });
        }
    }

    public long pasteBlocksFromJson(World world, Path sourcePath) throws IOException {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(sourcePath, "sourcePath");

        JsonArray array;
        try (Reader reader = Files.newBufferedReader(sourcePath, StandardCharsets.UTF_8)) {
            array = new Gson().fromJson(reader, JsonArray.class);
        }

        var w = ((CraftWorld) world).getHandle();

        long pastedBlocks = 0;

        for (JsonElement element : array) {
            JsonObject e = element.getAsJsonObject();
            int x = e.get("x").getAsInt();
            int y = e.get("y").getAsInt();
            int z = e.get("z").getAsInt();
            int typeId = e.get("type").getAsInt();
            byte data = e.get("data").getAsByte();
            var blockData = Block.getByCombinedId(
                    (typeId & 0xFFF) | ((data & 0xF) << 12));
            w.setTypeAndData(new BlockPosition(x, y, z), blockData, 2);
            pastedBlocks++;
        }

        world.save();

        return pastedBlocks;
    }

    @EventHandler
    public void onPlayerJoin(PlayerMultiChatEvent event) {
        event.setCancelled(true);
    }

}
