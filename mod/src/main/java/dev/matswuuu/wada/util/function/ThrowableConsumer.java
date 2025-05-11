package dev.matswuuu.wada.util.function;

@FunctionalInterface
public interface ThrowableConsumer<T> {

    void accept(T var1) throws Throwable;

}
