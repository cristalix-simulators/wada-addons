package dev.matswuuu.wada.util;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;

import java.awt.*;
import java.util.UUID;

@UtilityClass
public class ImageUtil {
    
    public void setTexture(Image element, String texture) {
        if (texture.startsWith("http")) {
            Enginex.getTextureManager().loadStaticTextureFromUrl(texture, texture)
                    .thenAccept(element::setTexture);
        } else {
            element.setTexture(texture);
        }
    }

}
