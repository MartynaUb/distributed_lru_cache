package lt.martyna.instance.grpc;

import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lt.martyna.common.proto.*;
import lt.martyna.instance.service.CacheService;
import net.devh.boot.grpc.server.service.GrpcService;
import lt.martyna.common.entity.Item;

@GrpcService
public class CacheGrpcServer extends CacheServiceGrpc.CacheServiceImplBase {
    private final CacheService cacheService;

    public CacheGrpcServer(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @Override
    public void getValue(GetValueRequest request, StreamObserver<GetValueResponse> responseObserver) {
        var value = cacheService.get(request.getKey());
        if (value.isEmpty()) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Key not found: " + request.getKey())
                    .asRuntimeException());
            return;
        }
        GetValueResponse response = GetValueResponse.newBuilder()
                .setValue(value.get().value())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void deleteValue(DeleteValueRequest request, StreamObserver<Empty> responseObserver) {
        cacheService.delete(request.getKey());

        responseObserver.onNext(Empty.newBuilder().build());
        responseObserver.onCompleted();
    }

    @Override
    public void putValue(PutValueRequest request, StreamObserver<Empty> responseObserver) {
        cacheService.put(new Item(request.getKey(), request.getValue()));

        responseObserver.onNext(Empty.newBuilder().build());
        responseObserver.onCompleted();
    }

    @Override
    public void getSize(GetSizeRequest request, StreamObserver<GetSizeResponse> responseObserver) {
        var size = cacheService.getSize();
        GetSizeResponse response = GetSizeResponse.newBuilder()
                .setSize(size)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
