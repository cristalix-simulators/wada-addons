package dev.matswuuu.wada.menu.donate.data.item;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@ToString
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpecialItemData extends DonateItemData {

    /**
     * URL или ResourceLocation
     */
    @NonNull
    String bannerImage;

}
