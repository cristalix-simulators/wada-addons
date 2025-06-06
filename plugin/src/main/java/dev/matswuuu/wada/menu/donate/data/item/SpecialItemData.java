package dev.matswuuu.wada.menu.donate.data.item;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class SpecialItemData extends DonateItemData {

    /**
     * URL или ResourceLocation
     */
    @NonNull
    String bannerImage;
}
