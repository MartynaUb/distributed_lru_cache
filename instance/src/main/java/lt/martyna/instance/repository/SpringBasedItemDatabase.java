package lt.martyna.instance.repository;

import lt.martyna.instance.entity.ItemEntity;
import lt.martyna.common.entity.Item;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@ConditionalOnProperty(name = "cache.storage", havingValue = "jpa", matchIfMissing = true)
public class SpringBasedItemDatabase implements ItemDatabase {
    private final ItemRepository itemRepository;

    public SpringBasedItemDatabase(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public void put(Item item) {
        itemRepository.save(new ItemEntity(item.key(), item.value()));
    }

    @Override
    public Optional<Item> get(String key) {
        return itemRepository.findById(key).map(item -> new Item(item.getKey(), item.getValue()));
    }

    @Override
    public void delete(String key) {
        itemRepository.deleteById(key);
    }
}

