package dev.matswuuu.wada.visual.display.item;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The client ({@code ClientItemDisplay} in the mod) reads the item under the
 * {@code "itemStack"} key, so the server must keep emitting exactly that key.
 * The mod bundle strips runtime annotations, therefore the key must come from
 * the field name itself rather than from Gson annotations on either side.
 */
class BukkitItemDisplayTest {

    @Test
    void itemStackSerializesUnderClientKey() {
        Gson gson = new GsonBuilder()
                .serializeNulls()
                .create();

        String json = gson.toJson(new BukkitItemDisplay());

        assertThat(json).contains("\"type\":\"bukkit-item\"");
        assertThat(json).contains("\"itemStack\"");
    }
}
