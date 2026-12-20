package lt.martyna.instance.util;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import org.springframework.stereotype.Component;

@Component
public class CacheMetrics {
    private final Counter hits;
    private final Counter misses;
    private final Gauge items;
    private final Histogram requestDurationHits;
    private final Histogram requestDurationMisses;

    public CacheMetrics(MeterRegistry registry) {
        var builder = Counter.builder("cache_operations_total");
        this.hits = builder.tags("result", "hit").register(registry);
        this.misses = builder.tags("result", "misses").register(registry);
        this.items = Gauge.builder().name("cache_items").build();
        this.requestDurationHits = Histogram.builder().name("cache_request_duration_ms").labelNames("result", "hit").classicUpperBounds(10,50,100,1000,5000).build();
        this.requestDurationMisses = Histogram.builder().name("cache_request_duration_ms").labelNames("result", "misses").classicUpperBounds(10,50,100,1000,5000).build();
    }

    public Counter getHits() {
        return hits;
    }

    public Counter getMisses() {
        return misses;
    }

    public Gauge getItems() {
        return items;
    }

    public Histogram getRequestDurationHits() {
        return requestDurationHits;
    }

    public Histogram getRequestDurationMisses() {
        return requestDurationMisses;
    }

}
