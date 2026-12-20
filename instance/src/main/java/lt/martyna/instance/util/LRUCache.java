package lt.martyna.instance.util;

import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
public class LRUCache<T> implements Cache<T> {

    private final int cacheSize;
    private final Map<String, Node<T>> hashMap;
    private final DoublyLinkedList<T> dll;

    private final CacheMetrics cacheMetrics;

    public LRUCache(int cacheSize, CacheMetrics cacheMetrics) {
        this.cacheSize = cacheSize;
        this.hashMap = new HashMap<>(cacheSize);
        this.cacheMetrics = cacheMetrics;
        this.dll = new DoublyLinkedList<>();
    }

    @Transactional(rollbackFor = Exception.class)
    public synchronized void put(String key, T item) {
        if (!hashMap.containsKey(key)) {
            checkCapacityAndDelete();
            Node<T> newNode = new Node<>(key, item);
            dll.addToHead(newNode);
            hashMap.put(key, newNode);
        }
        dll.moveToHead(hashMap.get(key));
        cacheMetrics.getItems().set(dll.size());
    }

    @Override
    public synchronized Optional<T> get(String key) {
        Node<T> node = hashMap.get(key);
        if (node != null) {
            dll.moveToHead(node);
            cacheMetrics.getHits().increment();
            return Optional.ofNullable(node.getData());
        }
        cacheMetrics.getMisses().increment();
        return Optional.empty();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized void delete(String key) {
        Node<T> node = hashMap.get(key);
        if (node != null) {
            dll.removeNode(node);
            hashMap.remove(key);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public synchronized void checkCapacityAndDelete() {
        if (dll.size() >= cacheSize) {
            String tailKey = dll.getTail().getKey();
            hashMap.remove(tailKey);
            dll.removeTail();
        }
    }

    @Override
    public synchronized Integer getSize() {
        return dll.size();
    }
}
