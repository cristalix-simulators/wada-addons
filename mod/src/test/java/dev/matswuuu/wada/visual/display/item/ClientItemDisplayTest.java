package dev.matswuuu.wada.visual.display.item;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import dev.xdark.clientapi.item.ItemStack;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The server ({@code BukkitItemDisplay}) sends the item under the {@code "itemStack"} key.
 * The mod bundle strips runtime annotations (including {@code @SerializedName}),
 * so this class must bind that key by field name alone. See the field comment
 * in {@link ClientItemDisplay}.
 */
class ClientItemDisplayTest {

    private static final String SERVER_JSON = "{\"type\":\"bukkit-item\",\"itemStack\":\"BASE64PAYLOAD\"}";

    @Test
    void itemStackFieldMatchesServerKey() throws Exception {
        Field field = ClientItemDisplay.class.getDeclaredField("itemStack");
        assertThat(field.getType()).isEqualTo(ItemStack.class);
    }

    @Test
    void itemStackSerializesUnderServerKey() {
        Gson gson = new GsonBuilder()
                .serializeNulls()
                .registerTypeAdapter(ItemStack.class, (JsonSerializer<ItemStack>) (o, type, context) ->
                        new JsonPrimitive("BASE64PAYLOAD"))
                .create();

        String json = gson.toJson(new ClientItemDisplay());

        assertThat(json).contains("\"itemStack\"");
    }

    @Test
    void itemStackDeserializesFromServerKey() {
        AtomicReference<String> received = new AtomicReference<>();
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(ItemStack.class, (JsonDeserializer<ItemStack>) (jsonElement, type, context) -> {
                    received.set(jsonElement.getAsString());
                    return null;
                })
                .create();

        gson.fromJson(SERVER_JSON, ClientItemDisplay.class);

        assertThat(received.get()).isEqualTo("BASE64PAYLOAD");
    }
}
