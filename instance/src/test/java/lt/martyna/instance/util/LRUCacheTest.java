package lt.martyna.instance.util;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LRUCacheTest {
    private CacheMetrics metrics;
    private LRUCache<String> cache;

    @BeforeEach
    void setUp() {
        metrics = new CacheMetrics(new SimpleMeterRegistry());
        cache = new LRUCache<>(2, metrics);
    }

    @Test
    void getMissingKeyReturnsEmpty() {
        assertEquals(Optional.empty(), cache.get("missing"));
    }

    @Test
    void putThenGetReturnsValue() {
        cache.put("a", "A");

        assertEquals(Optional.of("A"), cache.get("a"));
        assertEquals(1, cache.getSize());
    }

    @Test
    void putExistingKeyUpdatesValueWithoutGrowing() {
        cache.put("a", "A1");
        cache.put("a", "A2");

        assertEquals(Optional.of("A2"), cache.get("a"));
        assertEquals(1, cache.getSize());
    }

    @Test
    void putBeyondCapacityEvictsLeastRecentlyUsed() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");

        assertEquals(2, cache.getSize());
        assertEquals(Optional.empty(), cache.get("a"));
        assertEquals(Optional.of("B"), cache.get("b"));
        assertEquals(Optional.of("C"), cache.get("c"));
    }

    @Test
    void getMarksKeyAsRecentlyUsed() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.get("a");
        cache.put("c", "C");

        assertEquals(Optional.of("A"), cache.get("a"));
        assertEquals(Optional.empty(), cache.get("b"));
    }

    @Test
    void putExistingKeyMarksKeyAsRecentlyUsed() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("a", "A");
        cache.put("c", "C");

        assertEquals(Optional.of("A"), cache.get("a"));
        assertEquals(Optional.empty(), cache.get("b"));
    }

    @Test
    void deleteRemovesKeyAndShrinksSize() {
        cache.put("a", "A");

        cache.delete("a");

        assertEquals(Optional.empty(), cache.get("a"));
        assertEquals(0, cache.getSize());
    }

    @Test
    void deleteMissingKeyDoesNothing() {
        cache.put("a", "A");

        cache.delete("missing");

        assertEquals(1, cache.getSize());
        assertEquals(Optional.of("A"), cache.get("a"));
    }

    @Test
    void getCountsHitsAndMisses() {
        cache.put("a", "A");

        cache.get("a");
        cache.get("missing");

        assertEquals(1.0, metrics.getHits().count());
        assertEquals(1.0, metrics.getMisses().count());
    }

    @Test
    void nonPositiveSizeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new LRUCache<String>(0, metrics));
    }

    @Test
    void itemsGaugeFollowsPutsEvictionsAndDeletes() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");
        assertEquals(2, metrics.getItems());

        cache.delete("c");
        assertEquals(1, metrics.getItems());
    }
}
