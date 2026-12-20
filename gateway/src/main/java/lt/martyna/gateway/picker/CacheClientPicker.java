package lt.martyna.gateway.picker;

import lt.martyna.common.proto.CacheServiceGrpc;

import java.util.List;

public interface CacheClientPicker {
    CacheServiceGrpc.CacheServiceBlockingStub pickInstance (List<CacheServiceGrpc.CacheServiceBlockingStub> clients, String key);
}
