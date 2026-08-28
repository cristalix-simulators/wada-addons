package dev.matswuuu.wada.menu.donate.data.amount;

import lombok.*;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InputItemAmount extends ItemAmount {

    private int min;
    private int max;

    @Override
    public boolean isSingle() {
        return min == max;
    }

    @Override
    public int getMin() {
        return min;
    }

}