package dev.matswuuu.wada.util;

import dev.matswuuu.wada.WadaAddonsMod;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Image;
import lombok.experimental.UtilityClass;

import java.util.concurrent.CompletableFuture;

@UtilityClass
public class ImageUtil {

    public CompletableFuture<ResourceLocation> getResourceLocation(String texture) {
        CompletableFuture<ResourceLocation> future = new CompletableFuture<>();

        if (texture == null || texture.isEmpty()) {
            future.completeExceptionally(new IllegalArgumentException("texture must be not null and not empty"));
            return future;
        }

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
        getResourceLocation(texture)
                .whenComplete((resourceLocation, ex) -> {
                    if (ex != null) {
                        WadaAddonsMod.error("Failed to set image texture", ex);
                        return;
                    }

                    element.setTexture(resourceLocation);
                });
    }

}
