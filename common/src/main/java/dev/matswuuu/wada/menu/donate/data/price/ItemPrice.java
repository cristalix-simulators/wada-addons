package dev.matswuuu.wada.menu.donate.data.price;

import lombok.*;
import lombok.experimental.Accessors;

import java.util.Collection;
import java.util.Map;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class ItemPrice {

    private int type;

    abstract public Collection<String> getCurrencies();

    abstract public Map<String, Integer> getPrice(int selectedAmount);

}