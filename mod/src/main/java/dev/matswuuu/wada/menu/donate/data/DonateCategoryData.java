package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

@Builder
@Value
public class DonateCategoryData {

    @NonNull
    String name;
    @NonNull
    @Builder.Default
    List<? extends DonateItemData> items = new ArrayList<>();

}
