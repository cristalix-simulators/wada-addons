package dev.matswuuu.wada;

import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenuManager;
import dev.matswuuu.wada.menu.checkers.CheckersMenuManager;
import dev.matswuuu.wada.menu.donate.DonateMenuManager;
import dev.matswuuu.wada.menu.game2048.Game2048MenuManager;
import dev.matswuuu.wada.menu.gamechess.GameChessMenuManager;
import dev.matswuuu.wada.menu.minesweeper.MinesweeperMenuManager;
import dev.matswuuu.wada.menu.pacman.PacmanMenuManager;
import dev.matswuuu.wada.menu.stacktower.StackTowerMenuManager;
import dev.matswuuu.wada.menu.tictactoe.TicTacToeMenuManager;
import dev.matswuuu.wada.menu.tutorial.TutorialMenuManager;
import dev.matswuuu.wada.visual.display.Display;
import dev.matswuuu.wada.visual.display.item.ClientItemDisplay;
import dev.xdark.clientapi.event.Listener;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.JavaMod;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Supplier;

@Getter
@Setter
public class WadaAddonsMod extends JavaMod {

    private final Map<Class<? extends AbstractModule>, AbstractModule> modules = new HashMap<>();
    private ChannelManager channelManager;
    private MenuManager menuManager;
    private Listener internalListener;
    private Listener modulesListener;
    private boolean debug;

    public static void error(String error, Throwable throwable) {
        System.err.println("[Enginex WadaAddons] " + error);
        throwable.printStackTrace();
    }

    @Override
    public void onLoad() {
        this.onDisable.add(() -> {
            this.unloadModules();
//            this.clientApi.eventBus().unregisterAll(this.listener);
        });
//        this.internalListener = this.clientApi.eventBus().createListener();
        this.internalListener = Enginex.getListener();
//        this.modulesListener = this.clientApi.eventBus().createListener();
        this.modulesListener = Enginex.getListener();

        this.cleanAndReload();
    }

    @Override
    public void asyncOnLoad() {
        Display.REGISTRY.registerSubtype("bukkit-item", ClientItemDisplay.class);

        this.channelManager = new ChannelManager(this.internalListener);
        this.registerChannels();
        this.channelManager.send("ready_to_setup", new ModTransfer());
    }

    private void registerChannels() {
        this.channelManager.register("load", data -> {
            this.channelManager.send("loaded", new ModTransfer());
        });
        this.channelManager.register("reset", data -> {
            label19:
            while (data.isReadable()) {
                String name = data.readString();
                Iterator<AbstractModule> var3 = this.modules.values().iterator();

                AbstractModule module;
                do {
                    if (!var3.hasNext()) {
                        continue label19;
                    }

                    module = var3.next();
                } while (!module.getClass().getSimpleName().equals(name));

                module.unload();
                module.unregisterAllEvents();
                module.setLoaded(false);
            }
        });
        registerModule(MenuManager::new);
        registerModule(DonateMenuManager::new);
        registerModule(BattlePassMenuManager::new);
        registerModule(TutorialMenuManager::new);
        registerModule(Game2048MenuManager::new);
        registerModule(CheckersMenuManager::new);
        registerModule(GameChessMenuManager::new);
        registerModule(MinesweeperMenuManager::new);
        registerModule(TicTacToeMenuManager::new);
        registerModule(StackTowerMenuManager::new);
        registerModule(PacmanMenuManager::new);
    }

    public <T extends AbstractModule> void registerModule(Supplier<T> factory) {
        T module = factory.get();
        this.modules.put(module.getClass(), module);
        module.setWada(this);
        module.init();
        module.load();
    }

    private void unloadModules() {
        for (AbstractModule module : this.modules.values()) {
            if (module.isLoaded()) {
                try {
                    module.unload();
                    module.unregisterAllEvents();
                    module.setLoaded(false);
                } catch (Exception e) {
                    Enginex.log("Error on unload module " + module.getClass().getName());
                    e.printStackTrace();
                }
            }
        }
    }

    private void cleanAndReload() {
//        this.unloadModules();
//        Enginex.unload();
//        Enginex.internalInitialize(this);
//        Enginex.finishInternalInitialize();
//        Enginex.getInstance().setGlobalMod(true);
//        this.debug = false;
//        this.clientApi.eventBus().unregisterAll(this.listener);

        for (AbstractModule module : this.modules.values()) {
            if (module.isForceLoad() && !module.isLoaded()) {
                module.setLoaded(true);
                module.load();
            }
        }
    }

}
