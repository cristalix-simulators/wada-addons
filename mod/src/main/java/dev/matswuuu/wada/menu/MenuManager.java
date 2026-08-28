package dev.matswuuu.wada.menu;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.util.GsonUtil;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.ItemTools;
import gg.cristalix.enginex.color.Color;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import lombok.Generated;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Deque;
import java.util.Objects;

public class MenuManager extends AbstractModule {

    private Deque<AbstractMenu<?>> menuStack;
    private long lastMenuOpenTimestamp;

    @Override
    public void init() {
        GsonUtil.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(Color.class, (JsonDeserializer<Color>)
                    (jsonElement, type, context) -> new Color(jsonElement.getAsInt()));
        });
        GsonUtil.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(ItemStack.class, (JsonDeserializer<ItemStack>) (jsonElement, type, context) -> {
                String base64 = jsonElement.getAsString();
                byte[] bytes = Base64.getDecoder().decode(base64);
                ByteBuf buffer = Unpooled.wrappedBuffer(bytes);
                return ItemTools.read(buffer);
            });
        });
        GsonUtil.configure(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(Duration.class, (JsonDeserializer<Duration>) (jsonElement, type, context) -> {
                JsonPrimitive primitive = jsonElement.getAsJsonPrimitive();
                if (primitive.isString()) {
                    return Duration.parse(primitive.getAsString());
                } else if (primitive.isNumber()) {
                    return Duration.ofMillis(primitive.getAsLong());
                }

                throw new IllegalArgumentException("Invalid duration: " + primitive);
            });
        });

        this.setForceLoad(true);
        this.wada.setMenuManager(this);
    }

    @Override
    public void load() {
        this.lastMenuOpenTimestamp = System.currentTimeMillis();
        this.menuStack = new ArrayDeque<>();
    }

    @Override
    public void unload() {
        if (this.menuStack != null) {
            this.menuStack.clear();
        }

        this.menuStack = null;
    }

    public void open(AbstractMenu<?> menu) {
        if (!this.isClickCooldownActive()) {
            this.lastMenuOpenTimestamp = System.currentTimeMillis();
            Objects.requireNonNull(this.menuStack, "menuStack must not be null");
            this.menuStack.push(menu);
            menu.open();
        }
    }

    public boolean isClickCooldownActive() {
        return this.lastMenuOpenTimestamp + 400L > System.currentTimeMillis();
    }

    public void clearMenuStack() {
        if (this.menuStack != null) {
            this.menuStack.clear();
        }
    }

    @Generated
    public Deque<AbstractMenu<?>> getMenuStack() {
        return this.menuStack;
    }

}
