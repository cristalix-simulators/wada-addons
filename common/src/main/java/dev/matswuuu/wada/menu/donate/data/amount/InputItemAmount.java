package dev.matswuuu.wada.menu.donate.data.amount;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InputItemAmount extends ItemAmount {

    int min;
    int max;

    @Override
    public boolean isSingle() {
        return min == max;
    }

    @Override
    public int getMin() {
        return min;
    }

}