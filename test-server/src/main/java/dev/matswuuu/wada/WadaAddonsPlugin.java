package dev.matswuuu.wada;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenuTest;
import dev.matswuuu.wada.menu.battlepass.command.BattlePassCommand;
import dev.matswuuu.wada.menu.donate.DonateMenuTest;
import dev.matswuuu.wada.menu.donate.command.DonateCommand;
import dev.matswuuu.wada.menu.game2048.Game2048MenuTest;
import dev.matswuuu.wada.menu.game2048.command.Game2048Command;
import dev.matswuuu.wada.menu.gamechess.GameChessMenuTest;
import dev.matswuuu.wada.menu.gamechess.command.GameChessCommand;
import dev.matswuuu.wada.menu.minesweeper.MinesweeperMenuTest;
import dev.matswuuu.wada.menu.minesweeper.command.MinesweeperCommand;
import dev.matswuuu.wada.menu.pacman.PacmanMenuTest;
import dev.matswuuu.wada.menu.pacman.command.PacmanCommand;
import dev.matswuuu.wada.menu.stacktower.StackTowerMenuTest;
import dev.matswuuu.wada.menu.stacktower.command.StackTowerCommand;
import dev.matswuuu.wada.menu.tictactoe.TicTacToeMenuTest;
import dev.matswuuu.wada.menu.tictactoe.command.TicTacToeCommand;
import dev.matswuuu.wada.menu.tutorial.TutorialMenuTest;
import dev.matswuuu.wada.menu.tutorial.command.TutorialArchiveCommand;
import dev.matswuuu.wada.menu.tutorial.command.TutorialCommand;
import dev.matswuuu.wada.player.PlayerJoinEventListener;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.multichat.IMultiChatManager;
import gg.cristalix.wada.component.multichat.data.ChatData;
import gg.cristalix.wada.transfer.ModTransfer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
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
import ru.cristalix.core.map.LoadedMap;
import ru.cristalix.core.map.MapListDataItem;
import ru.cristalix.core.map.MapService;
import ru.cristalix.core.mod.IModDeliveryService;
import ru.cristalix.core.mod.ImplModDeliveryService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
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
        IRealmService realmService = IRealmService.get();
        RealmInfo realmInfo = realmService.getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        realmInfo.setMaxPlayers(25);
    }

    private void initMap() {
        CoreApi coreApi = CoreApi.get();
        MapService mapService = new MapService();
        coreApi.registerService(IMapService.class, mapService);

        MapListDataItem map = mapService.getLatestMapByGameTypeAndMapName("SCP", "lobby").orElseThrow();
        LoadedMap<World> loadedMap = mapService.loadMap(map.getLatest(), BukkitWorldLoader.INSTANCE).join();
        world = loadedMap.getWorld();
    }

    private void registerListeners() {
        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new PlayerJoinEventListener(this, world), this);
    }

    private void registerCommands() {
        CommandMap commandMap = Bukkit.getCommandMap();

        {
            PluginCommand pluginCommand = new PluginCommand("bp", this);
            pluginCommand.setExecutor(new BattlePassCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("donate", this);
            pluginCommand.setExecutor(new DonateCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("tta", this);
            pluginCommand.setExecutor(new TutorialArchiveCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("tt", this);
            pluginCommand.setExecutor(new TutorialCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("g2048", this);
            pluginCommand.setExecutor(new Game2048Command());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("minesweeper", this);
            pluginCommand.setExecutor(new MinesweeperCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("gchess", this);
            pluginCommand.setExecutor(new GameChessCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("ttt", this);
            pluginCommand.setExecutor(new TicTacToeCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("pacman", this);
            pluginCommand.setExecutor(new PacmanCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
        {
            PluginCommand pluginCommand = new PluginCommand("stacktower", this);
            pluginCommand.setExecutor(new StackTowerCommand());
            commandMap.register(pluginCommand.getName(), pluginCommand);
        }
    }

    private void initTest() {
//        CoreApi.get().registerService(IModDeliveryService.class, new ImplModDeliveryService(this));

        Wada wada = Wada.initialize(this);
        wada.getModLoader().loadModsFromFolder(true);

        WadaAddons.initialize(wada);

        new BattlePassMenuTest().init();
        new DonateMenuTest().init();
        new TutorialMenuTest().init();
        new Game2048MenuTest().init();
        new MinesweeperMenuTest().init();
        new GameChessMenuTest().init();
        new TicTacToeMenuTest().init();
        new PacmanMenuTest().init();
        new StackTowerMenuTest().init();

        IMultiChatManager m = wada.getMultiChatManager();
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
