package dev.violet.event;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Minimal typed event bus, no reflection. */
public class EventBus {
    private final Map<Class<?>, List<Consumer<?>>> listeners = new HashMap<>();

    public <T> void subscribe(Class<T> type, Consumer<T> listener) {
        listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public void unsubscribe(Class<?> type, Consumer<?> listener) {
        listeners.getOrDefault(type, new ArrayList<>()).remove(listener);
    }

    @SuppressWarnings("unchecked")
    public <T> void post(T event) {
        for (Consumer<?> c : listeners.getOrDefault(event.getClass(), List.of()))
            ((Consumer<T>) c).accept(event);
    }
}
