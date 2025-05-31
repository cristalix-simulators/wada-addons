package dev.matswuuu.wada;

import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenuManager;
import dev.matswuuu.wada.menu.donate.DonateMenuManager;
import dev.xdark.clientapi.event.Event;
import dev.xdark.clientapi.event.Listener;
import dev.xdark.clientapi.event.network.ServerConnect;
import dev.xdark.clientapi.event.network.ServerSwitch;
import gg.cristalix.enginex.manager.TextureManager;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.Getter;
import lombok.Setter;
import lombok.val;
import gg.cristalix.enginex.JavaMod;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.math.V3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Getter
@Setter
@SuppressWarnings("deprecation")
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
            this.clientApi.eventBus().unregisterAll(this.listener);
        });
        this.internalListener = this.clientApi.eventBus().createListener();
        this.modulesListener = this.clientApi.eventBus().createListener();
//        Enginex.getInstance().setGlobalMod(true);

        this.cleanAndReload();
    }

    @Override
    public void asyncOnLoad() {
        this.channelManager = new ChannelManager(this.internalListener);
        this.registerChannels();
        this.channelManager.send("ready_to_setup", new ModTransfer());
    }

    private void registerChannels() {
        Event.bus(ServerSwitch.class).register(this.internalListener, event -> {
//            System.out.println("Wada Server Switch");
            this.cleanAndReload();
            this.channelManager.send("ready_to_setup", new ModTransfer());
        }, 1);
        Event.bus(ServerConnect.class).register(this.internalListener, event -> {
//            System.out.println("Wada Server Connect");
            this.cleanAndReload();
            this.channelManager.send("ready_to_setup", new ModTransfer());
        }, 1);

        this.channelManager.register("load", data -> {
            ProtocolVersion.loadProtocols(data);
            ParticleSystem.initialize(this);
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
        this.registerModule(MenuManager.class);
        this.registerModule(DonateMenuManager.class);
        this.registerModule(BattlePassMenuManager.class);
    }

    public <T extends AbstractModule> void registerModule(Class<T> clazz) {
        AbstractModule module = this.modules.computeIfAbsent(clazz, clazz1 -> {
            try {
                return clazz1.newInstance();
            } catch (IllegalAccessException | InstantiationException var2x) {
                throw new RuntimeException(var2x);
            }
        });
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
                } catch (Exception var4) {
                    Enginex.log("Error on unload module " + module.getClass().getName());
                    var4.printStackTrace();
                }
            }
        }
    }

    private void cleanAndReload() {
        this.unloadModules();
        Enginex.unload();
        Enginex.internalInitialize(this);
        Enginex.finishInternalInitialize();
        Enginex.getInstance().setGlobalMod(true);
        this.debug = false;
        this.clientApi.eventBus().unregisterAll(this.listener);
        TextureManager textureManager = Enginex.getTextureManager();
        textureManager.loadStaticTextureFromUrl("https://storage.c7x.dev/wada/textures/end_screen_banner.png", "wada:textures/end_screen/banner");
        textureManager.loadTextureFromJar("wada", "dungeon-font", "/assets/text/dungeonFont.png");

        for (AbstractModule module : this.modules.values()) {
            if (module.isForceLoad() && !module.isLoaded()) {
                module.setLoaded(true);
                module.load();
            }
        }
    }

}
