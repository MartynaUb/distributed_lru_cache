package lt.martyna.instance.service;

import entity.Item;
import lombok.extern.slf4j.Slf4j;
import lt.martyna.instance.repository.ItemDatabase;
import lt.martyna.instance.util.Cache;
import lt.martyna.instance.util.CacheMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class CacheService {
    private final Cache<Item> cache;
    private final CacheMetrics cacheMetrics;
    private final ItemDatabase itemDatabase;
    private static final Logger log =
            LoggerFactory.getLogger(CacheService.class);

    @Autowired
    public CacheService(Cache<Item> cache, CacheMetrics cacheMetrics, ItemDatabase itemDatabase) {
        this.cache = cache;
        this.cacheMetrics = cacheMetrics;
        this.itemDatabase = itemDatabase;
    }

    public void put(Item item) {
        itemDatabase.put(item);
        cache.put(item.key(), item);
        log.info("Adding item to cache: {}", item);
    }

    public Optional<Item> get(String key) {
        var startTime = System.currentTimeMillis();
        var item = cache.get(key);
        var histogram = item.isPresent() ? cacheMetrics.getRequestDurationHits() : cacheMetrics.getRequestDurationMisses();

        item = item.or(() -> itemDatabase.get(key));

        var duration = System.currentTimeMillis() - startTime;
        histogram.observe(duration);

        return item;
    }

    public void delete(String key) {
        itemDatabase.delete(key);
        cache.delete(key);
        log.info("Deleting item from cache: {}", key);
    }

    public Integer getSize() {
        return cache.getSize();
    }
}

