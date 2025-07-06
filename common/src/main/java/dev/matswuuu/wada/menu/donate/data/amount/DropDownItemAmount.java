package dev.matswuuu.wada.menu.donate.data.amount;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class DropDownItemAmount extends ItemAmount {

    List<Integer> amounts;

    @Override
    public boolean isSingle() {
        return amounts.size() == 1;
    }

    @Override
    public int getMin() {
        return amounts.get(0);
    }

    public List<Integer> getAmounts() {
        amounts.sort(Integer::compare);
        return amounts;
    }

}