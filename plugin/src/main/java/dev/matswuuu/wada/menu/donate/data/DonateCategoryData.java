package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class DonateCategoryData {

    @NonNull
    String name;
    @NonNull
    List<? extends DonateItemData> items = new ArrayList<>();

    public <I extends DonateItemData> DonateCategoryData setItems(List<I> items) {
        this.items = items;
        return this;
    }

    public <I extends DonateItemData> DonateCategoryData setItems(I... items) {
        return setItems(Arrays.asList(items));
    }
}
