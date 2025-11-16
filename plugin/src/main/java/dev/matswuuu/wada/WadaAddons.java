package dev.matswuuu.wada;

import com.google.common.collect.Sets;
import dev.matswuuu.wada.menu.AddonsMenuManager;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import net.minecraft.server.v1_12_R1.PlayerConnection;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.mod.IModDeliveryService;
import ru.cristalix.core.mod.provider.InputStreamProvider;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WadaAddons implements Listener {

    private static WadaAddons instance;

    private final ConcurrentHashMap<UUID, CopyOnWriteArrayList<PacketPlayOutCustomPayload>> playerWaitingPackets = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> playerLoadStatus = new HashMap<>();

    @Getter(lazy = true)
    IAddonsMenuManager menuManager = new AddonsMenuManager();

    private WadaAddons(Wada wada, boolean persistentMod) {
        val path = persistentMod ? "/mods/persistent-wada-mod.jar" : "/mods/default-wada-mod.jar";
        loadMod(wada, path);

        registerBukkitEvents(this);

        WadaAddons.registerWadaChannel("loaded", (player, data) -> {
            playerLoadStatus.put(player.getUniqueId(), true);
            List<PacketPlayOutCustomPayload> waitingPackets = playerWaitingPackets.remove(player.getUniqueId());
            if (waitingPackets != null) {
                PlayerConnection connection = ((CraftPlayer) player).getHandle().playerConnection;
                for (PacketPlayOutCustomPayload packet : waitingPackets)
                    connection.sendPacket(packet);
            }
        });
        WadaAddons.registerWadaChannel("ready_to_setup", (player, data) -> {
            new ModTransfer().send("w3:load", player);
        });
    }

    @Deprecated
    private WadaAddons(ru.cristalix.wada.Wada wada) {
        val defaultMod = WadaAddons.class.getResourceAsStream("/mods/default-wada-mod.jar");
        wada.getModLoader().load("wada-addons", defaultMod);

        registerBukkitEvents(this);

        WadaAddons.registerWadaChannel("loaded", (player, data) -> {
            playerLoadStatus.put(player.getUniqueId(), true);
            List<PacketPlayOutCustomPayload> waitingPackets = playerWaitingPackets.remove(player.getUniqueId());
            if (waitingPackets != null) {
                PlayerConnection connection = ((CraftPlayer) player).getHandle().playerConnection;
                for (PacketPlayOutCustomPayload packet : waitingPackets)
                    connection.sendPacket(packet);
            }
        });
        WadaAddons.registerWadaChannel("ready_to_setup", (player, data) -> {
            new ModTransfer().send("w3:load", player);
        });
    }

    public static WadaAddons get() {
        return instance;
    }

    public static WadaAddons initialize(Wada wada, boolean persistentMod) {
        if (instance != null) {
            throw new IllegalStateException("Wada Addons has already been initialized");
        }

        instance = new WadaAddons(wada, persistentMod);
        return instance;
    }

    public static WadaAddons initialize(Wada wada) {
        return initialize(wada, false);
    }

    @Deprecated
    public static WadaAddons initialize(ru.cristalix.wada.Wada wada) {
        if (instance != null) {
            throw new IllegalStateException("Wada Addons has already been initialized");
        }

        instance = new WadaAddons(wada);
        return instance;
    }

    public static void registerBukkitEvents(Listener listener) {
        Bukkit.getServer().getPluginManager().registerEvents(listener, Wada.get().getBukkitPlugin());
    }

    public static void registerWadaChannel(String channel, BiConsumer<Player, ModTransfer> consumer) {
        ModTransfer.registerChannel(WadaChannel.PREFIX + channel, consumer);
    }

    @SneakyThrows
    private void loadMod(Wada wada, String path) {
        val modDeliveryService = IModDeliveryService.get();
        if (modDeliveryService == null) {
            val mod = WadaAddons.class.getResourceAsStream(path);
            wada.getModLoader().load("wada-addons", mod);
        } else {
            val is = WadaAddons.class.getResourceAsStream(path);
            val provider = new InputStreamProvider(is);
            modDeliveryService.registerProvider(provider);
        }
    }

    private boolean isChannelCanWait(String channel) {
        return channel.startsWith("w3:") && !channel.equals("w3:load");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        playerWaitingPackets.put(player.getUniqueId(), new CopyOnWriteArrayList<>());

        PlayerConnection connection = ((CraftPlayer) player).getHandle().playerConnection;
        ChannelPipeline pipeline = connection.networkManager.channel.pipeline();
        ChannelDuplexHandler channelDuplexHandler = new ChannelDuplexHandler() {

            @Override
            public void channelRead(ChannelHandlerContext channelHandlerContext, Object packet) throws Exception {
                super.channelRead(channelHandlerContext, packet);
            }

            @Override
            public void write(ChannelHandlerContext channelHandlerContext, Object packet, ChannelPromise channelPromise) throws Exception {
                if (packet instanceof PacketPlayOutCustomPayload) {
                    PacketPlayOutCustomPayload pc = (PacketPlayOutCustomPayload) packet;

                    boolean isLoaded = playerLoadStatus.getOrDefault(player.getUniqueId(), false);
                    if (!isLoaded) {
                        List<PacketPlayOutCustomPayload> waitingPackets = playerWaitingPackets.getOrDefault(player.getUniqueId(), null);
                        if (waitingPackets != null && isChannelCanWait(pc.a)) {
                            waitingPackets.add(pc);

                            if (waitingPackets.size() >= 1000) {
                                MinecraftServer.SERVER.postToMainThread(() -> player.kickPlayer("To many waiting packets"));
                            }
                            return;
                        }
                    }
                }
                super.write(channelHandlerContext, packet, channelPromise);
            }
        };

        UUID uniqueHandlerId = UUID.randomUUID();
        pipeline.addBefore("packet_handler", player.getName() + "_" + uniqueHandlerId, channelDuplexHandler);
    }

    @EventHandler
    private void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        playerWaitingPackets.remove(uuid);
        playerLoadStatus.remove(uuid);
    }

}
