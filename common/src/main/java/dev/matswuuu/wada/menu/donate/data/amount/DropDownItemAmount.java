package dev.matswuuu.wada.menu.donate.data.amount;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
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