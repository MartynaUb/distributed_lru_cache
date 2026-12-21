package lt.martyna.instance.repository;

import lt.martyna.common.entity.Item;

import java.util.Optional;

public interface ItemDatabase {
    void put(Item item);

    Optional<Item> get(String key);

    void delete(String key);
}
