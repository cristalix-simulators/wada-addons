package dev.matswuuu.wada;

import dev.matswuuu.wada.menu.AddonsMenuManager;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.menu.IMenuManager;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WadaAddons {

    private static final WadaAddons instance = new WadaAddons();

    @Getter(lazy = true)
    IAddonsMenuManager menuManager = new AddonsMenuManager(Wada.get());

    public WadaAddons() {
        val mod = WadaAddons.class.getResourceAsStream("/mods/wada-mod.jar");
        Wada.get().getModLoader().load("wada", mod);
    }

    public static WadaAddons get() {
        return instance;
    }

}
