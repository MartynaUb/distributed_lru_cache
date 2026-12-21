package lt.martyna.gateway.provider;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import lt.martyna.common.proto.CacheServiceGrpc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConfigBasedCacheClientProvider implements CacheClientProvider {
    private final List<ManagedChannel> channels = new ArrayList<>();
    private final List<CacheServiceGrpc.CacheServiceBlockingStub> clients;

    public ConfigBasedCacheClientProvider(@Value("${cache.instance.addresses}") List<String> addresses) {
        if (addresses.isEmpty()) {
            throw new IllegalArgumentException("cache.instance.addresses must not be empty");
        }
        var stubs = new ArrayList<CacheServiceGrpc.CacheServiceBlockingStub>();
        for (String address : addresses) {
            String[] parts = address.trim().split(":");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid cache instance address: " + address);
            }

            String host = parts[0];
            int port = Integer.parseInt(parts[1]);

            ManagedChannel channel = ManagedChannelBuilder
                    .forAddress(host, port)
                    .usePlaintext()
                    .build();

            channels.add(channel);
            stubs.add(CacheServiceGrpc.newBlockingStub(channel));
        }
        this.clients = List.copyOf(stubs);
    }

    @Override
    public List<CacheServiceGrpc.CacheServiceBlockingStub> getClients() {
        return clients;
    }

    @PreDestroy
    public void shutdown() {
        channels.forEach(ManagedChannel::shutdown);
    }
}
