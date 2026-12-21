package lt.martyna.gateway.controller;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lt.martyna.common.entity.Item;
import lt.martyna.common.proto.DeleteValueRequest;
import lt.martyna.common.proto.GetSizeRequest;
import lt.martyna.common.proto.GetValueRequest;
import lt.martyna.common.proto.PutValueRequest;
import lt.martyna.gateway.picker.CacheClientPicker;
import lt.martyna.gateway.provider.CacheClientProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cache")
public class CacheController {
    private final CacheClientProvider cacheClientProvider;
    private final CacheClientPicker cacheClientPicker;

    public CacheController(CacheClientProvider cacheClientProvider, CacheClientPicker cacheClientPicker) {
        this.cacheClientProvider = cacheClientProvider;
        this.cacheClientPicker = cacheClientPicker;
    }

    @PostMapping
    public ResponseEntity<Void> put(@RequestBody Item item) {
        var cache = cacheClientPicker.pickInstance(cacheClientProvider.getClients(), item.key());

        var request = PutValueRequest.newBuilder().setKey(item.key()).setValue(item.value()).build();
        var _ = cache.putValue(request);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{key}")
    public ResponseEntity<Item> get(@PathVariable String key) {
        var cache = cacheClientPicker.pickInstance(cacheClientProvider.getClients(), key);

        var request = GetValueRequest.newBuilder().setKey(key).build();
        try {
            var response = cache.getValue(request);
            return ResponseEntity.ok(new Item(key, response.getValue()));
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                return ResponseEntity.notFound().build();
            }
            throw e;
        }
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> delete(@PathVariable String key) {
        var cache = cacheClientPicker.pickInstance(cacheClientProvider.getClients(), key);

        var request = DeleteValueRequest.newBuilder().setKey(key).build();
        var _ = cache.deleteValue(request);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/size")
    public ResponseEntity<Integer> getSize() {
        var totalSize = cacheClientProvider.getClients().stream()
                .map(cache -> cache.getSize(GetSizeRequest.newBuilder().build()).getSize())
                .mapToInt(Integer::intValue)
                .sum();
        return ResponseEntity.ok(totalSize);
    }

}

