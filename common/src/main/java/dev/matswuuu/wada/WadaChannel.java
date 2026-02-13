package dev.matswuuu.wada;

import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public class WadaChannel {

    private final Set<String> CHANNELS = new HashSet<>();

    public final String PREFIX = "w3:";

    public final String SETTINGS_DONATE_MENU = register("menu:donate:settings");
    public final String OPEN_DONATE_MENU = register("menu:donate:open");
    public final String BALANCE_DONATE_MENU = register("menu:donate:balance");
    public final String REQUEST_ITEM_DONATE_MENU = register("menu:donate:req");
    public final String ITEM_DONATE_MENU = register("menu:donate:item");
    public final String BUY_DONATE_MENU = register("menu:donate:buy");
    public final String GIFT_DONATE_MENU = register("menu:donate:gift");
    public final String RESULT_BUY_DONATE_MENU = register("menu:donate:b:res");
    public final String RESULT_GIFT_DONATE_MENU = register("menu:donate:g:res");
    public final String ENTER_PROMO_CODE = register("menu:donate:p:ent");
    public final String RESULT_PROMO_CODE = register("menu:donate:p:res");
    public final String TOP_UP = register("menu:donate:top:up");

    public final String SETTINGS_BATTLE_PASS_MENU = register("menu:bp:settings");
    public final String OPEN_BATTLE_PASS_MENU = register("menu:bp:open");
    public final String DATA_BATTLE_PASS_MENU = register("menu:bp:data");
    public final String CLAIM_ITEM_BATTLE_PASS = register("menu:bp:claim");
    public final String CLAIM_MISSION_XP_BATTLE_PASS = register("menu:bp:xp");
    public final String CLAIM_ALL_MISSION_XP_BATTLE_PASS = register("menu:bp:xp-all");
    public final String BATTLE_PASS_INFO_REQUEST = register("menu:bp:info:req");
    public final String BATTLE_PASS_INFO_RESPONSE = register("menu:bp:info:res");
    public final String SKIP_LEVELS_BATTLE_PASS = register("menu:bp:skip");
    public final String BUY_BATTLE_PASS = register("menu:bp:buy");
    public final String GIFT_BATTLE_PASS = register("menu:bp:gift");

    public final String SETTINGS_TUTORIAL_MENU = register("menu:tt:settings");
    public final String OPEN_ARCHIVE_TUTORIAL_MENU = register("menu:artt:open");
    public final String OPEN_ARCHIVE_TOPIC_TUTORIAL_MENU = register("menu:artt:t-open");
    public final String PLAYER_READ_ARCHIVE_TOPIC = register("menu:artt:read");
    public final String OPEN_TUTORIAL_MENU = register("menu:tt:open");
    public final String TRY_OPEN_TUTORIAL_MENU = register("menu:tt:try:open");
    public final String SEARCH_TOPICS_TUTORIAL_MENU = register("menu:tt:srch");
    public final String SEARCH_RESULTS_TUTORIAL_MENU = register("menu:tt:srch:res");

    public String register(String channel) {
        assert !CHANNELS.contains(channel) : "duplicate channel: " + channel;
        CHANNELS.add(channel);
        return channel;
    }

}
