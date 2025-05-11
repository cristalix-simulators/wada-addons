package dev.matswuuu.wada.menu.donate.data.price;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Map;

@Data
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class ItemPrice {

    int type;

    abstract public Collection<String> getCurrencies();

    abstract public Map<String, Integer> getPrice(int selectedAmount);

}