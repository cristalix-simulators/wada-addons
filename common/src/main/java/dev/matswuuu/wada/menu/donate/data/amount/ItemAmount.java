package dev.matswuuu.wada.menu.donate.data.amount;

import lombok.EqualsAndHashCode;
import lombok.Value;

import java.util.List;

public abstract class ItemAmount {

    abstract public boolean isSingle();

    abstract public int getMin();

}
