package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class BannerData extends DonateObject {

    @NonNull
    List<TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    @NonNull
    String image;
    /**
     * Верхний текст над заголовком
     */
    String type;
    /**
     * Заголовок
     */
    String title;
    String description;
    ClickAction clickAction;
    /**
     * OPEN_URL - String. URL, который будет открыт при нажатии на баннер.
     * OPEN_CATEGORY - int. индекс категории, которая будет открыта.
     * OPEN_ITEM - String. ключ предмета, который будет открыть.
     */
    Object clickValue;

    public BannerData() {
        this.clazz = "banner";
    }

    public BannerData(BannerData bannerData) {
        super(bannerData);
        this.tags = new ArrayList<>(bannerData.tags);
        this.image = bannerData.image;
        this.type = bannerData.type;
        this.title = bannerData.title;
        this.description = bannerData.description;
        this.clickAction = bannerData.clickAction;
        this.clickValue = bannerData.clickValue;
    }

    @Override
    public DonateObject copy() {
        return new BannerData(this);
    }

    public enum ClickAction {
        OPEN_URL,
        OPEN_CATEGORY,
        OPEN_ITEM
    }

}
