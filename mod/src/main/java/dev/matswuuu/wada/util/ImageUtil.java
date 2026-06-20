package dev.matswuuu.wada.util;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Image;

import java.awt.*;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@UtilityClass
public class ImageUtil {

    public CompletableFuture<ResourceLocation> getResourceLocation(String texture) {
        CompletableFuture<ResourceLocation> future = new CompletableFuture<>();
        if (texture.startsWith("http")) {
            Enginex.getMinecraft().execute(() ->
                    Enginex.getTextureManager().loadStaticTextureFromUrl(texture, texture)
                            .thenAccept(future::complete)
            );
        } else {
            future.complete(ResourceLocation.of(texture));
        }
        return future;
    }

    public void setTexture(Image element, String texture) {
        getResourceLocation(texture).thenAccept(element::setTexture);
    }

}
