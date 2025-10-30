package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.jetbrains.annotations.NotNull;

@SuperBuilder
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public abstract class DonateObject {

    protected String clazz;

    /**
     * ID объекта
     */
    @NotNull
    String key;

    public DonateObject() {

    }

    public DonateObject(DonateObject donateObject) {
        this.clazz = donateObject.clazz;
        this.key = donateObject.key;
    }

    public DonateObject copy() {
        throw new AbstractMethodError();
    }

}
