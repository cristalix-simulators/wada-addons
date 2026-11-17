package dev.matswuuu.wada.util;

import dev.xdark.clientapi.resource.ResourceLocation;
import dev.xdark.clientapi.resource.ResourceManagerReloadListener;
import dev.xdark.clientapi.texture.RenderEngine;
import dev.xdark.clientapi.texture.Texture;
import gg.cristalix.enginex.Enginex;
import lombok.experimental.UtilityClass;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps resource-pack textures loaded across resource reloads.
 *
 * <p>When an image binds a location before the server resource pack is applied, the
 * render engine maps that location to its shared missing texture, and the vanilla reload
 * never replaces that mapping. Every location handed out through {@link #track} is
 * therefore re-checked on each resource reload and loaded again when it is not backed
 * by a texture this class uploaded.
 */
@UtilityClass
public class TextureLoader {

    private final Set<ResourceLocation> TRACKED = ConcurrentHashMap.newKeySet();
    /** Textures uploaded here, by location. Touched on the client thread only. */
    private final Map<ResourceLocation, Texture> OWNED = new HashMap<>();
    private final ResourceManagerReloadListener LISTENER = resourceManager -> reloadAll();

    public void register() {
        Enginex.getClientApi().resourceManager().registerReloadListener(LISTENER);
    }

    public void unregister() {
        Enginex.getClientApi().resourceManager().unregisterReloadListener(LISTENER);
        TRACKED.clear();
    }

    /**
     * Tracks a resource-pack location and makes sure it is loaded.
     *
     * @param texture resource-pack path, e.g. {@code wada:textures/foo.png}
     * @return the location to bind
     */
    public ResourceLocation track(String texture) {
        ResourceLocation location = ResourceLocation.of(texture);
        TRACKED.add(location);
        Enginex.getMinecraft().execute(() -> ensureLoaded(location));
        return location;
    }

    public void reloadAll() {
        Enginex.getMinecraft().execute(() -> {
            for (ResourceLocation location : TRACKED) {
                ensureLoaded(location);
            }
        });
    }

    private void ensureLoaded(ResourceLocation location) {
        RenderEngine renderEngine = Enginex.getClientApi().renderEngine();
        Texture current = renderEngine.getTexture(location);
        Texture owned = OWNED.get(location);
        if (owned != null && current != null && current.getGlTextureId() == owned.getGlTextureId()) {
            return;
        }

        // Never deleteTexture() here: after a failed load `current` is the engine-wide
        // missing texture, and deleting its GL id turns every other missing image black.
        Texture texture = renderEngine.newSimpleTexture(location);
        if (renderEngine.loadTexture(location, texture)) {
            OWNED.put(location, texture);
        } else {
            OWNED.remove(location);
        }
    }

}
