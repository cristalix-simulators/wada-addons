package dev.matswuuu.wada.menu.donate.data.item;

import dev.matswuuu.wada.menu.donate.data.DonateObject;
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

    public SpecialItemData(SpecialItemData donateItemData) {
        super(donateItemData);
        this.bannerImage = donateItemData.bannerImage;
    }

    @Override
    public DonateObject copy() {
        return new SpecialItemData(this);
    }

}
