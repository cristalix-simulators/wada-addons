package dev.matswuuu.wada.menu.donate.data.item;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class SpecialItemData extends DonateItemData {

    /**
     * URL или ResourceLocation
     */
    @NonNull
    String bannerImage;

    public SpecialItemData() {
        this.clazz = "special";
    }

}
