package dev.matswuuu.wada.visual.display.item;

import dev.matswuuu.wada.visual.display.item.ItemDisplay;
import lombok.Data;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@Data
public class BukkitItemDisplay implements ItemDisplay {

    public static final String TYPE = "bukkit-item";

    private String type = TYPE;

    private ItemStack itemStack;

    public BukkitItemDisplay() {
    }

    public BukkitItemDisplay(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getItem() {
        return (T) itemStack;
    }

    @Override
    public BukkitItemDisplay copy() {
        BukkitItemDisplay display = new BukkitItemDisplay();
        display.setItemStack(itemStack);
        return display;
    }

}
