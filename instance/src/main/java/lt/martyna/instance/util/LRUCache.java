package lt.martyna.instance.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class LRUCache<T> implements Cache<T> {
    private final int cacheSize;
    private final Map<String, Node<T>> hashMap;
    private final DoublyLinkedList<T> dll;

    private final CacheMetrics cacheMetrics;

    public LRUCache(int cacheSize, CacheMetrics cacheMetrics) {
        if (cacheSize <= 0) {
            throw new IllegalArgumentException("Cache size must be positive, was " + cacheSize);
        }
        this.cacheSize = cacheSize;
        this.hashMap = new HashMap<>(cacheSize);
        this.cacheMetrics = cacheMetrics;
        this.dll = new DoublyLinkedList<>();
    }

    @Override
    public synchronized void put(String key, T item) {
        Node<T> node = hashMap.get(key);
        if (node != null) {
            node.setData(item);
            dll.moveToHead(node);
        } else {
            evictIfFull();
            node = new Node<>(key, item);
            dll.addToHead(node);
            hashMap.put(key, node);
        }
        cacheMetrics.setItems(dll.size());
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
    public synchronized void delete(String key) {
        Node<T> node = hashMap.remove(key);
        if (node != null) {
            dll.removeNode(node);
            cacheMetrics.setItems(dll.size());
        }
    }

    @Override
    public synchronized Integer getSize() {
        return dll.size();
    }

    private void evictIfFull() {
        if (dll.size() >= cacheSize) {
            hashMap.remove(dll.getTail().getKey());
            dll.removeTail();
        }
    }
}
