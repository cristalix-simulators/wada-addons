package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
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
    String key;
    @NonNull
    String emoji;
    String tooltip;
    boolean hidden;
    boolean canTopUp;

}
