package lt.martyna.instance.util;

public class DoublyLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addToHead(Node<T> node) {
        node.prev = null;
        node.next = head;
        if (head == null) {
            tail = node;
        } else {
            head.prev = node;
        }
        head = node;
        size++;
    }

    public void removeTail() {
        if (tail == null) {
            throw new IllegalStateException("List is empty");
        }
        removeNode(tail);
    }

    public void moveToHead(Node<T> node) {
        if (node != head) {
            removeNode(node);
            addToHead(node);
        }
    }

    public void removeNode(Node<T> node) {
        if (node.prev == null) {
            head = node.next;
        } else {
            node.prev.next = node.next;
        }
        if (node.next == null) {
            tail = node.prev;
        } else {
            node.next.prev = node.prev;
        }
        node.prev = null;
        node.next = null;
        size--;
    }

    public int size() {
        return size;
    }

    public Node<T> getTail() {
        return tail;
    }
}
