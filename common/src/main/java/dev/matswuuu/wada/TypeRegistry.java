package dev.matswuuu.wada;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class TypeRegistry<T> {

    private final Map<String, Class<? extends T>> registry = new HashMap<>();
    private final Class<T> rootClass;
    private final String typeField;

    public TypeRegistry(Class<T> rootClass,
                        String typeField,
                        Consumer<Map<String, Class<? extends T>>> loader) {
        this.rootClass = rootClass;
        this.typeField = typeField;
        loader.accept(registry);
    }

    public TypeRegistry(Class<T> rootClass,
                        Consumer<Map<String, Class<? extends T>>> loader) {
        this(rootClass, "type", loader);
    }

    public TypeRegistry(Class<T> rootClass) {
        this(rootClass, "type", registry -> {});
    }

    public void registerSubtype(String type, Class<? extends T> subtype) {
        registry.put(type, subtype);
    }

    public Class<? extends T> getSubclass(String type) {
        return registry.get(type);
    }

    public String getSubtype(Class<? extends T> structureClass) {
        for (Map.Entry<String, Class<? extends T>> entry : registry.entrySet()) {
            if (entry.getValue().equals(structureClass)) {
                return entry.getKey();
            }
        }

        return null;
    }

    public String getTypeField() {
        return typeField;
    }

    public Class<T> getRootClass() {
        return rootClass;
    }
}
