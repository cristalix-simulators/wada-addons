package dev.matswuuu.wada.visual.display.item;

import com.google.gson.annotations.SerializedName;
import dev.xdark.clientapi.item.ItemStack;
import lombok.Data;

@Data
public class ClientItemDisplay implements ItemDisplay {

    private String type = "item";
    @SerializedName(value = "itemStack", alternate = "item")
    private ItemStack item;

    public ClientItemDisplay() {
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getItem() {
        return (T) item;
    }

    @Override
    public ClientItemDisplay copy() {
        ClientItemDisplay display = new ClientItemDisplay();
        display.setItem(item);
        return display;
    }

}
