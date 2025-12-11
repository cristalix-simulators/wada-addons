package dev.matswuuu.wada;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenuTest;
import dev.matswuuu.wada.menu.battlepass.command.BattlePassCommand;
import dev.matswuuu.wada.menu.donate.DonateMenuTest;
import dev.matswuuu.wada.menu.donate.command.DonateCommand;
import dev.matswuuu.wada.menu.tutorial.TutorialMenuTest;
import dev.matswuuu.wada.menu.tutorial.command.TutorialArchiveCommand;
import dev.matswuuu.wada.menu.tutorial.command.TutorialCommand;
import dev.matswuuu.wada.player.PlayerJoinEventListener;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.multichat.data.ChatData;
import gg.cristalix.wada.transfer.ModTransfer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.spigotmc.SpigotConfig;
import ru.cristalix.core.BukkitCorePlugin;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.IDefaultCommandService;
import ru.cristalix.core.chat.ChatService;
import ru.cristalix.core.command.BukkitCommandService;
import ru.cristalix.core.command.CommandHelper;
import ru.cristalix.core.command.ICommandService;
import ru.cristalix.core.map.BukkitWorldLoader;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.map.MapService;
import ru.cristalix.core.mod.IModDeliveryService;
import ru.cristalix.core.mod.ImplModDeliveryService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.core.spectate.SpectateService;
import ru.cristalix.core.util.PaperCheck;
import ru.cristalix.core.util.ServerExecutorService;
import ru.cristalix.core.util.UtilAnimation;
import ru.cristalix.core.util.UtilWorld;

import java.util.UUID;

public class WadaAddonsPlugin extends JavaPlugin {

    World world;

    private void initRealm() {
        var realmService = IRealmService.get();
        var realmInfo = realmService.getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setMaxPlayers(25);
    }

    private void initMap() {
        var coreApi = CoreApi.get();
        var mapService = new MapService();
        coreApi.registerService(IMapService.class, mapService);

        var map = mapService.getLatestMapByGameTypeAndMapName("SCP", "lobby").orElseThrow();
        var loadedMap = mapService.loadMap(map.getLatest(), BukkitWorldLoader.INSTANCE).join();
        world = loadedMap.getWorld();
    }

    private void registerListeners() {
        var pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new PlayerJoinEventListener(this, world), this);
    }

    private void registerCommands() {
        var commandMap = Bukkit.getCommandMap();

        {
            var pluginCommand = new PluginCommand("bp", this);
            pluginCommand.setExecutor(new BattlePassCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            var pluginCommand = new PluginCommand("donate", this);
            pluginCommand.setExecutor(new DonateCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            var pluginCommand = new PluginCommand("tta", this);
            pluginCommand.setExecutor(new TutorialArchiveCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            var pluginCommand = new PluginCommand("tt", this);
            pluginCommand.setExecutor(new TutorialCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
    }

    private void initTest() {
//        CoreApi.get().registerService(IModDeliveryService.class, new ImplModDeliveryService(this));

        var wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        WadaAddons.initialize(wada, true);

        new BattlePassMenuTest().init();
        new DonateMenuTest().init();
        new TutorialMenuTest().init();

        var m = wada.getMultiChatManager();
        m.setAutoSendChatOnJoin(true);
        m.createChats(ChatData.builder()
                        .chatId(UUID.randomUUID())
                .displayName("test").shortName("t").tag("tag").build());
    }

    @Override
    public void onLoad() {
        SpigotConfig.disableStatSaving = true;
        SpigotConfig.disableAdvancementSaving = true;
        PaperConfig.savePlayerData = false;
    }

    @Override
    public void onEnable() {
        initRealm();
        initMap();
        registerListeners();
        registerCommands();
        initTest();
    }

}
