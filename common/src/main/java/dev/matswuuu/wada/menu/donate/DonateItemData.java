package dev.matswuuu.wada.menu.donate;

import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

@Builder
@Value
public class DonateItemData {

    @Builder.Default
    List<TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    String image;
    String name;
    int price;

}
