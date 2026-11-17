package dev.matswuuu.wada.element;

import dev.matswuuu.wada.visual.display.Display;
import dev.matswuuu.wada.visual.display.item.ItemDisplay;
import dev.matswuuu.wada.visual.display.model.ModelDisplay;
import dev.matswuuu.wada.visual.display.text.TextDisplay;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import dev.matswuuu.wada.util.TextureLoader;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.model.type.UIBedrockModel;
import gg.cristalix.enginex.math.V3;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
public class CompoundDisplay extends AbstractElement<CompoundDisplay> {

    private Image image;
    private ItemRender itemRender;
    private UIBedrockModel model;
    private Text text;

    private ModelDisplay modelDisplay;

    public CompoundDisplay() {

    }

    public void reset() {
        removeChild(image, itemRender, model, text);
    }

    public CompoundDisplay getElement() {
        return this;
    }

    public CompoundDisplay setTexture(String texture) {
        if (texture.startsWith("http")) {
            String path = "storage:" + texture;
            Enginex.getMinecraft().execute(() ->
                    Enginex.getTextureManager().loadDynamicTextureFromUrl(texture, path).thenAccept(this::setTexture)
            );
            return this;
        } else {
            return setTexture(TextureLoader.track(texture));
        }
    }

    public CompoundDisplay setTexture(ResourceLocation texture) {
        if (image == null) {
            image = new Image(texture)
                    .setSize(getSize());
        }
        image.setTexture(texture);
        addChild(image);
        removeChild(model, itemRender, text);
        return this;
    }

    public CompoundDisplay setItem(ItemStack itemStack) {
        if (itemRender == null) {
            itemRender = new ItemRender()
                    .setSize(getSize());
        }
        itemRender.setItem(itemStack);
        addChild(itemRender);
        removeChild(model, image, text);
        return this;
    }

    public CompoundDisplay setText(TextDisplay textDisplay) {
        if (text == null) {
            text = new Text()
                    .setSize(getSize());
        }
        applyText(text, textDisplay);
        addChild(text);
        removeChild(model, itemRender, image);

        return this;
    }

    public CompoundDisplay setModel(ModelDisplay modelDisplay) {
        this.modelDisplay = modelDisplay;
        if (model != null) {
            removeChild(model);
        }

        model = new UIBedrockModel(modelDisplay.getPath()) {
            @Override
            public String getForceTexture() {
                return modelDisplay.getTexturePath();
            }
        };
        model.setSize(getSize());

        addChild(model);
        removeChild(itemRender, image, text);

        model.setModelScale((float) (model.getSizeX() / modelDisplay.getBaseSize()));

        if (modelDisplay.getPath() != null) {
            model.setModelPath(modelDisplay.getPath());
        }
        if (modelDisplay.getAnimation() != null) {
            model.setAnimation(modelDisplay.getAnimation());
        }
        if (modelDisplay.getPos() != null) {
            V3 pos = from(modelDisplay.getPos()).multiply(model.getModelScale() * 0.8);
            model.setModelPosition(pos);
        }
        if (modelDisplay.getRotation() != null) {
            model.setModelRotation(from(modelDisplay.getRotation()));
        }

        return this;
    }

    public CompoundDisplay apply(Display display) {
        if (display instanceof TextureDisplay) {
            TextureDisplay textureDisplay = (TextureDisplay) display;
            if (textureDisplay.isValid()) {
                setTexture(textureDisplay.getPath());
            }
        } else if (display instanceof ModelDisplay) {
            ModelDisplay modelDisplay = (ModelDisplay) display;
            if (modelDisplay.isValid()) {
                setModel(modelDisplay);
            }
        } else if (display instanceof ItemDisplay) {
            ItemDisplay itemDisplay = (ItemDisplay) display;
            if (itemDisplay.isValid()) {
                setItem(itemDisplay.getItem());
            }
        } else if (display instanceof TextDisplay) {
            TextDisplay textDisplay = (TextDisplay) display;
            if (textDisplay.isValid()) {
                setText(textDisplay);
            }
        }
        return this;
    }

    @Override
    public CompoundDisplay setSize(V3 size) {
        if (image != null) {
            image.setSize(size);
        }
        if (itemRender != null) {
            itemRender.setSize(size);
        }
        if (model != null) {
            model.setSize(size);
            setModel(modelDisplay);
        }
        if (text != null) {
            text.setClientAutoSkip(size.getX() / 2);
        }
        return super.setSize(size);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {

    }

    public static Text applyText(Text text, TextDisplay display) {
        text.setValue(display.getText());
        if (display.getFont() != null) {
            text.setFont(display.getFont());
        }
        return text;
    }

    private static V3 from(double[] v3) {
        if (v3.length == 0) {
            return new V3();
        } else if (v3.length == 2) {
            return new V3(v3[0], v3[1]);
        } else if (v3.length == 3) {
            return new V3(v3[0], v3[1], v3[2]);
        } else {
            throw new IllegalArgumentException("Invalid vector length");
        }
    }

}
