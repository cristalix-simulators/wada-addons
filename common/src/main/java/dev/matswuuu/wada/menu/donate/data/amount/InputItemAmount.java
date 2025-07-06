package dev.matswuuu.wada.menu.donate.data.amount;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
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