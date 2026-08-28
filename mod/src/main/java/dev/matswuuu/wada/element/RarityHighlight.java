package dev.matswuuu.wada.element;

import dev.matswuuu.wada.WadaAddonsTexture;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

public class RarityHighlight extends Mask {

    private final Image image = new Image();

    public RarityHighlight() {
        addChild(image);
    }

    public RarityHighlight setTexture(String texture, V3 size, double scale) {
        ImageUtil.setTexture(image, texture);
        image.setSize(size);
        image.setScale(scale);
        return this;
    }

    public RarityHighlight setRarityColor(Color color) {
        image.setColor(color);
        return this;
    }

    public RarityHighlight setTextureOriginAndAlign(V3 textureOrigin, V3 textureAlign) {
        image.setOrigin(textureOrigin);
        image.setAlign(textureAlign);
        return this;
    }

    public RarityHighlight setTextureOriginAndAlign(V3 textureOriginAndAlign) {
        return setTextureOriginAndAlign(textureOriginAndAlign, textureOriginAndAlign);
    }

}
