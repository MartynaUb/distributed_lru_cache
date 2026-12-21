package lt.martyna.instance.configuration;

import lt.martyna.common.entity.Item;
import lt.martyna.instance.util.Cache;
import lt.martyna.instance.util.CacheMetrics;
import lt.martyna.instance.util.LRUCache;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DistributedCacheApplicationConfig {
    @Bean
    public Cache<Item> cache(@Value("${cache.size}") int cacheSize, CacheMetrics cacheMetrics) {
        return new LRUCache<>(cacheSize, cacheMetrics);
    }
}
