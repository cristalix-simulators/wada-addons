package dev.matswuuu.wada;

import dev.matswuuu.wada.menu.AddonsMenuManager;
import dev.matswuuu.wada.menu.IAddonsMenuManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.menu.IMenuManager;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WadaAddons {

    @Getter(lazy = true)
    IAddonsMenuManager menuManager = new AddonsMenuManager(Wada.get());

}
