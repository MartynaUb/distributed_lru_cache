package lt.martyna.instance.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DoublyLinkedListTest {
    private DoublyLinkedList<String> list;
    private Node<String> a;
    private Node<String> b;
    private Node<String> c;

    @BeforeEach
    void setUp() {
        list = new DoublyLinkedList<>();
        a = new Node<>("a", "A");
        b = new Node<>("b", "B");
        c = new Node<>("c", "C");
    }

    private void addAbc() {
        list.addToHead(a);
        list.addToHead(b);
        list.addToHead(c);
    }

    private List<String> drainKeys() {
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < 10 && list.getTail() != null; i++) {
            keys.add(list.getTail().getKey());
            list.removeTail();
        }
        return keys;
    }

    @Test
    void newListIsEmpty() {
        assertEquals(0, list.size());
        assertNull(list.getTail());
    }

    @Test
    void addToHeadIncreasesSizeAndFirstAddedIsTail() {
        addAbc();

        assertEquals(3, list.size());
        assertEquals("a", list.getTail().getKey());
        assertEquals(List.of("a", "b", "c"), drainKeys());
    }

    @Test
    void removeTailOnEmptyListThrows() {
        assertThrows(IllegalStateException.class, () -> list.removeTail());
    }

    @Test
    void removeTailOnSingleElementEmptiesList() {
        list.addToHead(a);

        list.removeTail();

        assertEquals(0, list.size());
        assertNull(list.getTail());
    }

    @Test
    void removeTailMakesPreviousNodeTheNewTail() {
        addAbc();

        list.removeTail();

        assertEquals(2, list.size());
        assertEquals("b", list.getTail().getKey());
    }

    @Test
    void moveToHeadOnHeadKeepsOrder() {
        addAbc();

        list.moveToHead(c);

        assertEquals(3, list.size());
        assertEquals(List.of("a", "b", "c"), drainKeys());
    }

    @Test
    void moveToHeadOnTailMakesNextNodeTheTail() {
        addAbc();

        list.moveToHead(a);

        assertEquals(3, list.size());
        assertEquals("b", list.getTail().getKey());
        assertEquals(List.of("b", "c", "a"), drainKeys());
    }

    @Test
    void moveToHeadOnMiddleNodeMovesItToFront() {
        addAbc();

        list.moveToHead(b);

        assertEquals(3, list.size());
        assertEquals("a", list.getTail().getKey());
        assertEquals(List.of("a", "c", "b"), drainKeys());
    }

    @Test
    void removeNodeOnOnlyNodeEmptiesList() {
        list.addToHead(a);

        list.removeNode(a);

        assertEquals(0, list.size());
        assertNull(list.getTail());
    }

    @Test
    void removeNodeOnHead() {
        addAbc();

        list.removeNode(c);

        assertEquals(2, list.size());
        assertEquals(List.of("a", "b"), drainKeys());
    }

    @Test
    void removeNodeOnTail() {
        addAbc();

        list.removeNode(a);

        assertEquals(2, list.size());
        assertEquals("b", list.getTail().getKey());
        assertEquals(List.of("b", "c"), drainKeys());
    }

    @Test
    void removeNodeOnMiddleNode() {
        addAbc();

        list.removeNode(b);

        assertEquals(2, list.size());
        assertEquals(List.of("a", "c"), drainKeys());
    }
}
