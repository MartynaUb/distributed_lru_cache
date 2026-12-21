package lt.martyna.instance.service;

import lt.martyna.common.entity.Item;
import lt.martyna.instance.repository.ItemDatabase;
import lt.martyna.instance.util.Cache;
import lt.martyna.instance.util.CacheMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class CacheService {
    private static final Logger log = LoggerFactory.getLogger(CacheService.class);

    private final Cache<Item> cache;
    private final CacheMetrics cacheMetrics;
    private final ItemDatabase itemDatabase;

    public CacheService(Cache<Item> cache, CacheMetrics cacheMetrics, ItemDatabase itemDatabase) {
        this.cache = cache;
        this.cacheMetrics = cacheMetrics;
        this.itemDatabase = itemDatabase;
    }

    public void put(Item item) {
        itemDatabase.put(item);
        cache.put(item.key(), item);
        log.info("Added item to cache: {}", item.key());
    }

    public Optional<Item> get(String key) {
        long startTime = System.nanoTime();

        Optional<Item> cached = cache.get(key);
        if (cached.isPresent()) {
            cacheMetrics.getRequestDurationHits().record(System.nanoTime() - startTime, TimeUnit.NANOSECONDS);
            return cached;
        }

        Optional<Item> stored = itemDatabase.get(key);
        stored.ifPresent(item -> cache.put(key, item));
        cacheMetrics.getRequestDurationMisses().record(System.nanoTime() - startTime, TimeUnit.NANOSECONDS);
        return stored;
    }

    public void delete(String key) {
        itemDatabase.delete(key);
        cache.delete(key);
        log.info("Deleted item from cache: {}", key);
    }

    public Integer getSize() {
        return cache.getSize();
    }
}
