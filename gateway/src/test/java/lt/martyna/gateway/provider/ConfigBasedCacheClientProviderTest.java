package lt.martyna.gateway.provider;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfigBasedCacheClientProviderTest {
    @Test
    void createsOneClientPerAddressInConfigOrder() {
        var provider = new ConfigBasedCacheClientProvider(List.of("host-b:9091", "host-a:9090"));

        var authorities = provider.getClients().stream().map(client -> client.getChannel().authority()).toList();

        assertEquals(List.of("host-b:9091", "host-a:9090"), authorities);
        provider.shutdown();
    }

    @Test
    void addressWithoutPortIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ConfigBasedCacheClientProvider(List.of("localhost")));
    }

    @Test
    void emptyAddressListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ConfigBasedCacheClientProvider(List.of()));
    }
}
