package lt.martyna.gateway.provider;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lt.martyna.common.proto.CacheServiceGrpc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class ConfigBasedCacheClientProvider implements CacheClientProvider {

    private final Map<String, CacheServiceGrpc.CacheServiceBlockingStub> clients =
            new ConcurrentHashMap<>();

    public ConfigBasedCacheClientProvider(@Value("${cache.instance.addresses}") List<String> addresses) {
        for (String address : addresses) {

            String[] parts = address.split(":");
            if (parts.length != 2) {
                throw new IllegalArgumentException(STR."Invalid cache instance address: \{address}");
            }

            String host = parts[0];
            int port = Integer.parseInt(parts[1]);

            ManagedChannel channel = ManagedChannelBuilder
                    .forAddress(host, port)
                    .usePlaintext()
                    .build();

            CacheServiceGrpc.CacheServiceBlockingStub client =
                    CacheServiceGrpc.newBlockingStub(channel);

            clients.put(address, client);
        }
    }

    @Override
    public List<CacheServiceGrpc.CacheServiceBlockingStub> getClients() {
        return clients.values().stream().toList();
    }
}
