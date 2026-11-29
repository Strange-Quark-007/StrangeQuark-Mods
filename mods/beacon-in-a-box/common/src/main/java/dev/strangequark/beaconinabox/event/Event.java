package dev.strangequark.beaconinabox.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;


public final class Event<T> {

    private final List<T> listeners = new CopyOnWriteArrayList<>();
    private final T invoker;

    private Event(Function<List<T>, T> invokerFactory) {
        this.invoker = invokerFactory.apply(this.listeners);
    }

    public static <T> Event<T> create(Function<List<T>, T> invokerFactory) {
        return new Event<>(invokerFactory);
    }

    public void register(T listener) {
        this.listeners.add(listener);
    }

    public T invoker() {
        return this.invoker;
    }
}
