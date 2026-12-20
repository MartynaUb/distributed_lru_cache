package lt.martyna.instance.util;

public class Node<T> {

    String key;
    T data;

    public Node<T> prev;
    public Node<T> next;

    public Node(String key, T data) {
        this.key = key;
        this.data = data;
    }

    public T getData() {
        return data;
    }

    public String getKey() {
        return key;
    }
}

