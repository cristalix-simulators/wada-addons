package dev.matswuuu.wada.element;

import dev.matswuuu.wada.util.ImageUtil;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.item.ItemRender;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CompoundDisplay {

    AbstractElement<?> element;

    public CompoundDisplay(String texture) {
        this.element = new Image();
        ImageUtil.setTexture((Image) element, texture);
    }

    public CompoundDisplay(ResourceLocation texture) {
        this.element = new Image(texture);
    }

    public CompoundDisplay(ItemStack itemStack) {
        this.element = new ItemRender(itemStack);
    }

}
