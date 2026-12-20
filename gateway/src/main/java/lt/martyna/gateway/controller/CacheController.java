package lt.martyna.gateway.controller;

import entity.Item;
import lt.martyna.common.proto.DeleteValueRequest;
import lt.martyna.common.proto.GetSizeRequest;
import lt.martyna.common.proto.GetValueRequest;
import lt.martyna.common.proto.PutValueRequest;
import lt.martyna.gateway.picker.CacheClientPicker;
import lt.martyna.gateway.provider.CacheClientProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/*
  Task is to implement LRU distributed cache that would put content in map and also write it to underlying storage.
  Implement in memory cache using Map + Doubly Linked List to get ~O(1) puts, gets and deletes. +
  Make cache configurable, so you can select number of items in the cache and different storage types.

Next step:
Make DoublyLinkedList thread safe +
Introduce cache interface, try making the cache value generic, this might need to also add string key value to the function methods +
handle transactions +
Update Cache Service to depend on cache interface +
Update CacheService to fetch missing data from storage interface and update cache interface +
Implement underlying storage interface to use mysql and blob storage like gcs +
write -> db -> cache
config flag - enable > async i db

Add unit tests
Add grpc endpoint

add logging +
  Add monitoring:
    * gauge for items in the cache
    * counter for cache hits, misses
    * histogram for the cache hit requests, database request
 */

//create background job that calls this api periodically, setup grafana, plus promql and see how your metrics change
@RestController("/cache")
public class CacheController {

    private final CacheClientProvider cacheClientProvider;
    private final CacheClientPicker cacheClientPicker;

    @Autowired
    public CacheController(CacheClientProvider cacheClientProvider, CacheClientPicker cacheClientPicker) {
        this.cacheClientProvider = cacheClientProvider;
        this.cacheClientPicker = cacheClientPicker;
    }

    @PostMapping("/")
    public ResponseEntity<Void> put(Item item) {
        var cache = cacheClientPicker.pickInstance(cacheClientProvider.getClients(), item.key());

        var request = PutValueRequest.newBuilder().setKey(item.key()).setValue(item.value()).build();
        var _ = cache.putValue(request);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{key}")
    public ResponseEntity<Item> get(@PathVariable String key) {
        var cache = cacheClientPicker.pickInstance(cacheClientProvider.getClients(), key);

        var request = GetValueRequest.newBuilder().setKey(key).build();
        var response = cache.getValue(request);

        return ResponseEntity.ok(new Item(key, response.getValue()));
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
                .reduce(0, Integer::sum);
        return ResponseEntity.ok(totalSize);
    }

}

