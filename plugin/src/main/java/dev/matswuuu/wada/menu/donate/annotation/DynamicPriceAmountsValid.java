package dev.matswuuu.wada.menu.donate.annotation;

import dev.matswuuu.wada.menu.donate.validator.DynamicPriceAmountsValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DynamicPriceAmountsValidator.class)
public @interface DynamicPriceAmountsValid {

    String message() default "Dynamic prices must configure every possible item amount";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
