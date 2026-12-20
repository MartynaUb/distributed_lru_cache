package lt.martyna.instance.repository;


import entity.Item;

import java.util.Optional;

public interface ItemDatabase {
    void put(Item item);

    Optional<Item> get(String key);

    void delete(String key);
}
