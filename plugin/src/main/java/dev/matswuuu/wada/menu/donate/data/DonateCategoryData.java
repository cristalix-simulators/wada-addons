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
@NoArgsConstructor
public class DonateCategoryData {

    @NonNull
    String name;
    @NonNull
    List<? extends DonateItemData> items = new ArrayList<>();

    public DonateCategoryData(String name) {
        this.name = name;
    }

    public DonateCategoryData() {
    }

    public DonateCategoryData setItems(List<? extends DonateItemData> items) {
        this.items = items;
        return this;
    }

    public DonateCategoryData setItems(DonateItemData... items) {
        return setItems(Arrays.asList(items));
    }

}
