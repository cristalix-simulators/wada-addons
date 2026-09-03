package dev.matswuuu.wada.menu.donate.data.amount;

import lombok.*;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@AllArgsConstructor
public class DropDownItemAmount extends ItemAmount {

    private List<Integer> amounts;

    public DropDownItemAmount() {

    }

    @Override
    public boolean isSingle() {
        return amounts.size() == 1;
    }

    @Override
    public int getMin() {
        return amounts.get(0);
    }

    public List<Integer> getAmounts() {
        return amounts.stream()
                .sorted(Integer::compare)
                .collect(Collectors.toList());
    }

}