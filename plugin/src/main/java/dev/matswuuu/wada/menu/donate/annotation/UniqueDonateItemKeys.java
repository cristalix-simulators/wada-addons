package dev.matswuuu.wada.menu.donate.annotation;

import dev.matswuuu.wada.menu.donate.validator.UniqueDonateItemKeysValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueDonateItemKeysValidator.class)
public @interface UniqueDonateItemKeys {

    String message() default "Donate item keys must be unique";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}