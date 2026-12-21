package lt.martyna.gateway.controller;

import com.google.protobuf.Empty;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lt.martyna.common.proto.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CacheControllerIntegrationTest {
    private static final FakeCacheInstance INSTANCE_1 = new FakeCacheInstance();
    private static final FakeCacheInstance INSTANCE_2 = new FakeCacheInstance();

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void cacheInstances(DynamicPropertyRegistry registry) {
        registry.add("cache.instance.addresses",
                () -> "localhost:" + INSTANCE_1.port() + ",localhost:" + INSTANCE_2.port());
    }

    @BeforeEach
    void clearInstances() {
        INSTANCE_1.values.clear();
        INSTANCE_2.values.clear();
    }

    @AfterAll
    static void stopInstances() {
        INSTANCE_1.server.shutdownNow();
        INSTANCE_2.server.shutdownNow();
    }

    private void put(String key, String value) throws Exception {
        mockMvc.perform(post("/cache")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"key\":\"" + key + "\",\"value\":\"" + value + "\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void putThenGetReturnsItem() throws Exception {
        put("a", "A");

        mockMvc.perform(get("/cache/a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").value("a"))
                .andExpect(jsonPath("$.value").value("A"));
    }

    @Test
    void getMissingKeyReturns404() throws Exception {
        mockMvc.perform(get("/cache/missing")).andExpect(status().isNotFound());
    }

    @Test
    void deleteRemovesItem() throws Exception {
        put("a", "A");

        mockMvc.perform(delete("/cache/a")).andExpect(status().isOk());

        mockMvc.perform(get("/cache/a")).andExpect(status().isNotFound());
    }

    @Test
    void keysAreSpreadAcrossInstancesAndSizeIsTheirSum() throws Exception {
        for (int i = 0; i < 20; i++) {
            put("key-" + i, "value-" + i);
        }

        assertEquals(20, INSTANCE_1.values.size() + INSTANCE_2.values.size());
        assertEquals(true, INSTANCE_1.values.size() > 0 && INSTANCE_2.values.size() > 0);
        mockMvc.perform(get("/cache/size"))
                .andExpect(status().isOk())
                .andExpect(content().string("20"));
    }

    private static final class FakeCacheInstance extends CacheServiceGrpc.CacheServiceImplBase {
        final Map<String, String> values = new ConcurrentHashMap<>();
        final Server server;

        FakeCacheInstance() {
            try {
                server = ServerBuilder.forPort(0).addService(this).build().start();
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }

        int port() {
            return server.getPort();
        }

        @Override
        public void getValue(GetValueRequest request, StreamObserver<GetValueResponse> observer) {
            String value = values.get(request.getKey());
            if (value == null) {
                observer.onError(Status.NOT_FOUND.asRuntimeException());
                return;
            }
            observer.onNext(GetValueResponse.newBuilder().setValue(value).build());
            observer.onCompleted();
        }

        @Override
        public void putValue(PutValueRequest request, StreamObserver<Empty> observer) {
            values.put(request.getKey(), request.getValue());
            observer.onNext(Empty.getDefaultInstance());
            observer.onCompleted();
        }

        @Override
        public void deleteValue(DeleteValueRequest request, StreamObserver<Empty> observer) {
            values.remove(request.getKey());
            observer.onNext(Empty.getDefaultInstance());
            observer.onCompleted();
        }

        @Override
        public void getSize(GetSizeRequest request, StreamObserver<GetSizeResponse> observer) {
            observer.onNext(GetSizeResponse.newBuilder().setSize(values.size()).build());
            observer.onCompleted();
        }
    }
}
