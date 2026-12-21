package lt.martyna.instance.util;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class CacheMetrics {
    private final Counter hits;
    private final Counter misses;
    private final AtomicInteger items;
    private final Timer requestDurationHits;
    private final Timer requestDurationMisses;

    public CacheMetrics(MeterRegistry registry) {
        this.hits = Counter.builder("cache_operations").tag("result", "hit").register(registry);
        this.misses = Counter.builder("cache_operations").tag("result", "miss").register(registry);
        this.items = registry.gauge("cache_items", new AtomicInteger());
        this.requestDurationHits = requestTimer(registry, "hit");
        this.requestDurationMisses = requestTimer(registry, "miss");
    }

    private static Timer requestTimer(MeterRegistry registry, String result) {
        return Timer.builder("cache_request_duration")
                .tag("result", result)
                .serviceLevelObjectives(Duration.ofMillis(10), Duration.ofMillis(50), Duration.ofMillis(100),
                        Duration.ofSeconds(1), Duration.ofSeconds(5))
                .register(registry);
    }

    public Counter getHits() {
        return hits;
    }

    public Counter getMisses() {
        return misses;
    }

    public int getItems() {
        return items.get();
    }

    public void setItems(int count) {
        items.set(count);
    }

    public Timer getRequestDurationHits() {
        return requestDurationHits;
    }

    public Timer getRequestDurationMisses() {
        return requestDurationMisses;
    }
}
