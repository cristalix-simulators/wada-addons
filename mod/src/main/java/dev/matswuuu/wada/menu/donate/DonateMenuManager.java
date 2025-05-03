package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.AbstractModule;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateMenuManager extends AbstractModule {

    DonateMenu donateMenu;

    @Override
    public void init() {
    }

    @Override
    public void load() {
        donateMenu = new DonateMenu(wada.getMenuManager());
    }

    @Override
    public void unload() {
        donateMenu = null;
    }

}
