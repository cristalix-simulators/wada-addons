package dev.matswuuu.wada;

import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public class WadaChannel {

    private final Set<String> CHANNELS = new HashSet<>();

    public final String SETTINGS_DONATE_MENU = "menu:donate:settings";
    public final String OPEN_DONATE_MENU = "menu:donate:open";

    public String register(String channel) {
        assert !CHANNELS.contains(channel);
        CHANNELS.add(channel);
        return channel;
    }

}
