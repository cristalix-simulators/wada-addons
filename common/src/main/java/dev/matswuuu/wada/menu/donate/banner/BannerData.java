package dev.matswuuu.wada.menu.donate.banner;

import dev.matswuuu.wada.menu.donate.TagData;
import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

@Builder
@Value
public class BannerData {

    @Builder.Default
    List<TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    String image;
    /**
     * Верхний текст над заголовком
     */
    String type;
    String title;
    String description;

}
