package lt.martyna.instance.grpc;

import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import lt.martyna.common.proto.*;
import lt.martyna.instance.entity.ItemEntity;
import lt.martyna.instance.repository.ItemRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "grpc.server.port=-1",
        "grpc.server.in-process-name=cache-instance-test",
        "cache.size=2"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CacheGrpcServerIntegrationTest {
    @Autowired
    private ItemRepository itemRepository;

    private ManagedChannel channel;
    private CacheServiceGrpc.CacheServiceBlockingStub stub;

    @BeforeEach
    void setUp() {
        channel = InProcessChannelBuilder.forName("cache-instance-test").directExecutor().build();
        stub = CacheServiceGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void tearDown() {
        channel.shutdownNow();
    }

    private void put(String key, String value) {
        stub.putValue(PutValueRequest.newBuilder().setKey(key).setValue(value).build());
    }

    private String get(String key) {
        return stub.getValue(GetValueRequest.newBuilder().setKey(key).build()).getValue();
    }

    private int size() {
        return stub.getSize(GetSizeRequest.getDefaultInstance()).getSize();
    }

    @Test
    void putStoresValueInCacheAndDatabase() {
        put("a", "A");

        assertEquals("A", get("a"));
        assertEquals(1, size());
        assertEquals("A", itemRepository.findById("a").orElseThrow().getValue());
    }

    @Test
    void getMissingKeyReturnsNotFound() {
        var error = assertThrows(StatusRuntimeException.class, () -> get("missing"));

        assertEquals(Status.Code.NOT_FOUND, error.getStatus().getCode());
    }

    @Test
    void deleteRemovesValueFromCacheAndDatabase() {
        put("a", "A");

        stub.deleteValue(DeleteValueRequest.newBuilder().setKey("a").build());

        assertEquals(0, size());
        assertTrue(itemRepository.findById("a").isEmpty());
        assertThrows(StatusRuntimeException.class, () -> get("a"));
    }

    @Test
    void evictedValueIsStillServedFromDatabase() {
        put("a", "A");
        put("b", "B");
        put("c", "C");
        assertEquals(2, size());

        assertEquals("A", get("a"));
    }

    @Test
    void valueOnlyInDatabaseIsLoadedIntoCache() {
        itemRepository.save(new ItemEntity("db-only", "D"));

        assertEquals("D", get("db-only"));
        assertEquals(1, size());
    }
}
