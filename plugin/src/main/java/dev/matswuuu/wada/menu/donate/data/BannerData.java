package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@AllArgsConstructor
public class BannerData extends DonateObject {

    @NotNull
    private List<@Valid TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    @NotBlank
    private String image;
    /**
     * Верхний текст над заголовком
     */
    private String type;
    /**
     * Заголовок
     */
    private String title;
    private String description;
    private ClickAction clickAction;
    /**
     * OPEN_URL - String. URL, который будет открыт при нажатии на баннер.
     * OPEN_CATEGORY - int. индекс категории, которая будет открыта.
     * OPEN_ITEM - String. ключ предмета, который будет открыть.
     */
    private Object clickValue;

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
