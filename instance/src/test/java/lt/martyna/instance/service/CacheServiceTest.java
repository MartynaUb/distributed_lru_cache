package lt.martyna.instance.service;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import lt.martyna.common.entity.Item;
import lt.martyna.instance.repository.ItemDatabase;
import lt.martyna.instance.util.CacheMetrics;
import lt.martyna.instance.util.LRUCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CacheServiceTest {
    private final Item item = new Item("a", "A");

    private ItemDatabase database;
    private LRUCache<Item> cache;
    private CacheMetrics metrics;
    private CacheService service;

    @BeforeEach
    void setUp() {
        database = mock(ItemDatabase.class);
        metrics = new CacheMetrics(new SimpleMeterRegistry());
        cache = new LRUCache<>(10, metrics);
        service = new CacheService(cache, metrics, database);
    }

    @Test
    void putWritesToDatabaseAndCache() {
        service.put(item);

        verify(database).put(item);
        assertEquals(Optional.of(item), cache.get("a"));
    }

    @Test
    void getServesCachedItemWithoutDatabase() {
        cache.put("a", item);

        assertEquals(Optional.of(item), service.get("a"));
        verifyNoInteractions(database);
        assertEquals(1, metrics.getRequestDurationHits().count());
    }

    @Test
    void getOnCacheMissLoadsFromDatabaseIntoCache() {
        when(database.get("a")).thenReturn(Optional.of(item));

        assertEquals(Optional.of(item), service.get("a"));
        assertEquals(1, cache.getSize());
        assertEquals(1, metrics.getRequestDurationMisses().count());

        service.get("a");
        verify(database, times(1)).get("a");
    }

    @Test
    void getMissingEverywhereReturnsEmpty() {
        when(database.get("a")).thenReturn(Optional.empty());

        assertEquals(Optional.empty(), service.get("a"));
        assertEquals(0, cache.getSize());
    }

    @Test
    void deleteRemovesFromDatabaseAndCache() {
        cache.put("a", item);

        service.delete("a");

        verify(database).delete("a");
        assertEquals(0, cache.getSize());
    }
}
