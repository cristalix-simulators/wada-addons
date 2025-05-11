package dev.matswuuu.wada;

import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public class WadaChannel {

    private final Set<String> CHANNELS = new HashSet<>();

    public final String SETTINGS_DONATE_MENU = register("menu:donate:settings");
    public final String OPEN_DONATE_MENU = register("menu:donate:open");
    public final String BALANCE_DONATE_MENU = register("menu:donate:balance");
    public final String REQUEST_ITEM_DONATE_MENU = register("menu:donate:req");
    public final String ITEM_DONATE_MENU = register("menu:donate:item");
    public final String BUY_DONATE_MENU = register("menu:donate:buy");
    public final String RESULT_BUY_DONATE_MENU = register("menu:donate:b:res");
    public final String ENTER_PROMO_CODE = register("menu:donate:p:ent");
    public final String RESULT_PROMO_CODE = register("menu:donate:p:res");

    public String register(String channel) {
        assert !CHANNELS.contains(channel) : "duplicate channel: " + channel;
        CHANNELS.add(channel);
        return channel;
    }

}
