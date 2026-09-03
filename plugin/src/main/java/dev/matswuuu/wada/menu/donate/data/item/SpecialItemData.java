package dev.matswuuu.wada.menu.donate.data.item;

import dev.matswuuu.wada.menu.donate.data.DonateObject;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@AllArgsConstructor
public class SpecialItemData extends DonateItemData {

    /**
     * URL или ResourceLocation
     */
    @NotBlank
    private String bannerImage;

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
