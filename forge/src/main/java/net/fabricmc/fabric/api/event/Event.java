package net.fabricmc.fabric.api.event;

import java.util.List;

/**
 * Fabric-style event. Должен быть КЛАССОМ: скомпилированный код вызывает
 * {@code register} через invokevirtual, и интерфейс здесь даёт
 * IncompatibleClassChangeError при загрузке мода.
 */
public class Event<T> {
    private final List<T> listeners;

    public Event(List<T> listeners) {
        this.listeners = listeners;
    }

    public void register(T listener) {
        this.listeners.add(listener);
    }

    /** Все подписчики — нужны мосту, чтобы проиграть событие вручную. */
    public List<T> invokers() {
        return this.listeners;
    }

    public static <T> Event<T> of(List<T> listeners) {
        return new Event<T>(listeners);
    }
}
