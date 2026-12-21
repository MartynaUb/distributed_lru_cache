package lt.martyna.instance.util;

public class Node<T> {
    private final String key;
    private T data;

    Node<T> prev;
    Node<T> next;

    public Node(String key, T data) {
        this.key = key;
        this.data = data;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getKey() {
        return key;
    }
}
