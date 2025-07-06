package dev.matswuuu.wada.menu.donate.data.price;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Map;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public abstract class ItemPrice {

    int type;

    abstract public Collection<String> getCurrencies();

    abstract public Map<String, Integer> getPrice(int selectedAmount);

}