package lt.martyna.instance.util;

public class DoublyLinkedList<T> {

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addToHead(Node<T> newNode) {
        if (head == null) {
            head = tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
    }

    public void removeTail() {
        if (tail == null) {
            throw new IllegalStateException("List is empty");
        }

        if (head == tail) {
            head = tail = null;
        } else {
            tail = tail.prev;
            tail.next = null;
        }
        size--;
    }

    public void moveToHead(Node<T> node) {
        if (node != head) {
            if (node == tail) {
                node.prev = tail;
            } else {
                node.prev.next = node.next;
                node.next.prev = node.prev;
                head = node;
            }
        }
    }

    public synchronized void removeNode(Node<T> node) {
        if (node == head) {
            head = node.next;
        } else if (node == tail) {
            node.prev = tail;
        } else {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            head = node;
        }
    }

    public synchronized int size() {
        return size;
    }

    public synchronized Node<T> getTail() {
        return tail;
    }
}

