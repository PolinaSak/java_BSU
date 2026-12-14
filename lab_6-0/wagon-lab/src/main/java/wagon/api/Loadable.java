package wagon.api;

/**
 * Загрузка и разгрузка.
 *
 * @param <T> что загружается: груз или количество пассажиров
 */
public interface Loadable<T> {
    void load(T item);

    void unload(T item);

    void finishOperation();
}
