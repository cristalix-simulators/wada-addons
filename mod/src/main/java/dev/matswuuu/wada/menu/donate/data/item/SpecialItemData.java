package dev.matswuuu.wada.menu.donate.data.item;

import lombok.*;
import lombok.experimental.SuperBuilder;

@ToString
@SuperBuilder
@Getter
public class SpecialItemData extends DonateItemData {

    /**
     * URL или ResourceLocation
     */
    @NonNull
    private final String bannerImage;

}
