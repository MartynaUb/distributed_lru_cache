package lt.martyna.gateway.provider;

import lt.martyna.common.proto.CacheServiceGrpc;

import java.util.List;

public interface CacheClientProvider {

    List<CacheServiceGrpc.CacheServiceBlockingStub> getClients();
}
