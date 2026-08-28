package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Currency {

    public static final Currency CRYSTALS = new Currency()
            .setKey("crystals")
            .setEmoji("\uE03B")
            .setTooltip("Кристаллики")
            .setCanTopUp(true);
    public static final Currency COINS = new Currency()
            .setKey("coins")
            .setEmoji("\uE10F")
            .setTooltip("Бонусы");
    public static final Currency DONATE = new Currency()
            .setKey("donate")
            .setEmoji("\uE03B")
            .setTooltip("Донат-валюта")
            .setCanTopUp(true);

    @NonNull
    private String key;
    @NonNull
    private String emoji;
    private String tooltip;
    private boolean hidden;
    private boolean canTopUp;

}
