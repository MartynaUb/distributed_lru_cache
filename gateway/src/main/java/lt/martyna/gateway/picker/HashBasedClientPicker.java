package lt.martyna.gateway.picker;

import lt.martyna.common.proto.CacheServiceGrpc;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HashBasedClientPicker implements CacheClientPicker {
    @Override
    public CacheServiceGrpc.CacheServiceBlockingStub pickInstance(List<CacheServiceGrpc.CacheServiceBlockingStub> clients, String key) {
        if (clients.isEmpty()) {
            throw new IllegalStateException("No cache instances configured");
        }
        var clientIndex = Math.floorMod(key.hashCode(), clients.size());
        return clients.get(clientIndex);
    }
}
