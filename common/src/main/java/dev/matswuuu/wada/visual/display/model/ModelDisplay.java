package dev.matswuuu.wada.visual.display.model;

import dev.matswuuu.wada.visual.display.Display;
import lombok.Data;

@Data
public class ModelDisplay implements Display {

    public static final String TYPE = "model";

    private String type = TYPE;
    private String path;
    private String texturePath;
    private String animation = "idle";
    private float scale = 1;
    private double baseSize = 16;
    private double[] pos = {};
    private double[] rotation = {};

    public boolean isValid() {
        String path = getPath();
        return path != null && !path.isEmpty();
    }

    @Override
    public ModelDisplay copy() {
        ModelDisplay display = new ModelDisplay();
        copyTo(display);
        return display;
    }

    protected void copyTo(ModelDisplay target) {
        target.setPath(getPath());
        target.setTexturePath(getTexturePath());
        target.setAnimation(getAnimation());
        target.setScale(getScale());
        target.setBaseSize(getBaseSize());
        target.setPos(getPos().clone());
        target.setRotation(getRotation().clone());
    }

}
