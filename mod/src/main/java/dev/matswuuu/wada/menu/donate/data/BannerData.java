package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerData extends DonateObject {

    @NonNull
    private List<TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    @NonNull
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
     * OPEN_CATEGORY - int. индекс категории, которая будет открыта. OPEN_ITEM -
     * String. ключ предмета, который будет открыть.
     */
    private Object clickValue;

    public enum ClickAction {
        OPEN_URL,
        OPEN_CATEGORY,
        OPEN_ITEM
    }

}
