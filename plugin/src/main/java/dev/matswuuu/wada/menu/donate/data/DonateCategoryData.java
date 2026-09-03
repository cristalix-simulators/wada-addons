package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Accessors(chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DonateCategoryData {

    @NotBlank
    private String name;
    @NotEmpty
    private List<@Valid ? extends DonateItemData> items = new ArrayList<>();

    public <I extends DonateItemData> DonateCategoryData setItems(List<I> items) {
        this.items = items;
        return this;
    }

    public <I extends DonateItemData> DonateCategoryData setItems(I... items) {
        return setItems(Arrays.asList(items));
    }
}
