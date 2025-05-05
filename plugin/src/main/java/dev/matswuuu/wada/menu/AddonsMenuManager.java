package dev.matswuuu.wada.menu;

import dev.matswuuu.wada.menu.donate.DonateMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.wada.AbstractModule;
import ru.cristalix.wada.Wada;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AddonsMenuManager extends AbstractModule implements IAddonsMenuManager {

    IDonateMenuModule donateMenuModule = new DonateMenuModule(this);

    public AddonsMenuManager(Wada wada) {
        super(wada);
    }

    @Override
    public IDonateMenuModule getDonateMenu() {
        return donateMenuModule;
    }

}
