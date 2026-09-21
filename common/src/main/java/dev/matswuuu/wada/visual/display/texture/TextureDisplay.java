package dev.matswuuu.wada.visual.display.texture;

import dev.matswuuu.wada.visual.display.Display;
import lombok.Data;

@Data
public class TextureDisplay implements Display {

    public static final String TYPE = "texture";

    private String type = TYPE;
    private String path;
    private String hash;
    private int frames;
    private int fps;

    public TextureDisplay() {

    }

    public TextureDisplay(String path) {
        this.path = path;
    }

    public TextureDisplay(String path, String hash) {
        this.path = path;
        this.hash = hash;
    }

    public boolean isValid() {
        String path = getPath();
        return path != null && !path.isEmpty();
    }

    @Override
    public TextureDisplay copy() {
        TextureDisplay display = new TextureDisplay();
        copyTo(display);
        return display;
    }

    protected void copyTo(TextureDisplay target) {
        target.setPath(getPath());
        target.setHash(getHash());
    }

}
