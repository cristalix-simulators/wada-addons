package dev.matswuuu.wada;

import dev.matswuuu.wada.menu.AddonsMenuManager;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import gg.cristalix.wada.transfer.ModTransfer;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import net.minecraft.server.v1_12_R1.PlayerConnection;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.util.ProtocolVersion;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WadaAddons implements Listener {

    private static WadaAddons instance;

    private final ConcurrentHashMap<UUID, CopyOnWriteArrayList<PacketPlayOutCustomPayload>> playerWaitingPackets = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> playerLoadStatus = new HashMap<>();

    @Getter(lazy = true)
    IAddonsMenuManager menuManager = new AddonsMenuManager(Wada.get());

    private WadaAddons(Wada wada) {
        val mod = WadaAddons.class.getResourceAsStream("/mods/wada-mod.jar");
        wada.getModLoader().load("wada-addons", mod);

        wada.registerBukkitEvents(this);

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
            ProtocolVersion.PROTOCOLS_DATA.send("w3:load", player);
        });
    }

    private WadaAddons(ru.cristalix.wada.Wada wada) {
        val mod = WadaAddons.class.getResourceAsStream("/mods/wada-mod.jar");
        wada.getModLoader().load("wada-addons", mod);

        wada.registerBukkitEvents(this);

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
            ProtocolVersion.PROTOCOLS_DATA.send("w3:load", player);
        });
    }

    public static WadaAddons get() {
        return instance;
    }

    /**
     * @deprecated Use {@link WadaAddons#initialize(Wada wada)}
     */
    @Deprecated
    public static WadaAddons initialize() {
        return initialize(Wada.get());
    }

    public static WadaAddons initialize(Wada wada) {
        if (instance != null) {
            throw new IllegalStateException("Wada Addons has already been initialized");
        }

        instance = new WadaAddons(wada);
        return instance;
    }

    public static WadaAddons initialize(ru.cristalix.wada.Wada wada) {
        if (instance != null) {
            throw new IllegalStateException("Wada Addons has already been initialized");
        }

        instance = new WadaAddons(wada);
        return instance;
    }

    public static void registerWadaChannel(String channel, BiConsumer<Player, ModTransfer> consumer) {
        ModTransfer.registerChannel(WadaChannel.PREFIX + channel, consumer);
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
