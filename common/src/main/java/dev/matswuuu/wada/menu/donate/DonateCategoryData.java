package dev.matswuuu.wada.menu.donate;

import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

@Builder
@Value
public class DonateCategoryData {

    String name;
    @Builder.Default
    List<DonateItemData> items = new ArrayList<>();

}
