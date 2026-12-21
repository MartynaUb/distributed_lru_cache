package lt.martyna.gateway.picker;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lt.martyna.common.proto.CacheServiceGrpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HashBasedClientPickerTest {
    private final HashBasedClientPicker picker = new HashBasedClientPicker();
    private final ManagedChannel channel = ManagedChannelBuilder.forTarget("localhost:1").usePlaintext().build();
    private final List<CacheServiceGrpc.CacheServiceBlockingStub> clients = List.of(
            CacheServiceGrpc.newBlockingStub(channel),
            CacheServiceGrpc.newBlockingStub(channel),
            CacheServiceGrpc.newBlockingStub(channel));

    @AfterEach
    void tearDown() {
        channel.shutdownNow();
    }

    @Test
    void sameKeyAlwaysPicksSameClient() {
        assertSame(picker.pickInstance(clients, "key"), picker.pickInstance(clients, "key"));
    }

    @Test
    void keyWithNegativeHashCodeStillPicksAClient() {
        assertTrue("xyzxyzxyz".hashCode() < 0);

        assertTrue(clients.contains(picker.pickInstance(clients, "xyzxyzxyz")));
    }

    @Test
    void emptyClientListIsRejected() {
        assertThrows(IllegalStateException.class, () -> picker.pickInstance(List.of(), "key"));
    }
}
