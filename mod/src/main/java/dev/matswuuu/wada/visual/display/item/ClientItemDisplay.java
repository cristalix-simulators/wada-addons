package dev.matswuuu.wada.visual.display.item;

import dev.xdark.clientapi.item.ItemStack;
import lombok.Data;

@Data
public class ClientItemDisplay implements ItemDisplay {

    private String type = "item";
    // The field name must match the server's JSON key ("itemStack").
    // Do not rename it or bind it via @SerializedName: the mod bundle
    // strips runtime annotations, so Gson falls back to field names.
    private ItemStack itemStack;

    public ClientItemDisplay() {
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getItem() {
        return (T) itemStack;
    }

    @Override
    public ClientItemDisplay copy() {
        ClientItemDisplay display = new ClientItemDisplay();
        display.setItemStack(itemStack);
        return display;
    }

}
