package lt.martyna.gateway.picker;

import lt.martyna.common.proto.CacheServiceGrpc;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HashBasedClientPicker implements CacheClientPicker{
    @Override
    public CacheServiceGrpc.CacheServiceBlockingStub pickInstance(List<CacheServiceGrpc.CacheServiceBlockingStub> clients, String key) {
        var clientIndex = key.hashCode() % clients.size();
        return clients.get(clientIndex);
    }
}
