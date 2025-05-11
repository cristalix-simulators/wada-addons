package dev.matswuuu.wada.menu;

import com.google.gson.*;
import dev.matswuuu.wada.menu.donate.DonateMenuModule;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.wada.AbstractModule;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AddonsMenuManager extends AbstractModule implements IAddonsMenuManager {

    IDonateMenuModule donateMenuModule = new DonateMenuModule(this);

    public AddonsMenuManager(Wada wada) {
        super(wada);

        GlobalSerializers.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(Color.class,
                    (JsonSerializer<Color>) (o, type, context) -> new JsonPrimitive(o.getDecimal()));
            gsonBuilder.registerTypeAdapter(Color.class, (JsonDeserializer<Color>)
                    (jsonElement, type, jsonDeserializationContext) -> {
                val decimal = jsonElement.getAsInt();
                val r = (float) (decimal >> 16 & 255) / 255D;
                val g = (float) (decimal >> 8 & 255) / 255D;
                val b = (float) (decimal & 255) / 255D;
                val alpha = (float) (decimal >> 24 & 255) / 255D;
                return new Color(r, g, b, alpha);
            });
        });
    }

    @Override
    public IDonateMenuModule getDonateMenu() {
        return donateMenuModule;
    }

}
