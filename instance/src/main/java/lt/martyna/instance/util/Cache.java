package lt.martyna.instance.util;

import java.util.Optional;

public interface Cache<T> {
    void put(String key, T item);

    Optional<T> get(String key);

    void delete(String key);

    Integer getSize();


}
