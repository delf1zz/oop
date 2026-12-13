package ru.nsu.egorov.hashtable.node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class HashNodeTest {

    @Test
    void gettersAndSettersWorkCorrectly() {
        HashNode<String, Integer> nextNode = new HashNode<>(2, "b", 20, null);
        HashNode<String, Integer> node = new HashNode<>(1, "a", 10, nextNode);

        assertEquals(1, node.getHash());
        assertEquals("a", node.getKey());
        assertEquals(10, node.getValue());
        assertSame(nextNode, node.getNext());

        node.setValue(99);
        node.setNext(null);

        assertEquals(99, node.getValue());
        assertNull(node.getNext());
        assertEquals("a=99", node.toString());
    }

    @Test
    void equalsAndHashCodeFollowEntryContract() {
        HashNode<String, Integer> first = new HashNode<>(1, "key", 100, null);
        HashNode<String, Integer> second = new HashNode<>(999, "key", 100, null);
        HashNode<String, Integer> differentKey = new HashNode<>(1, "other", 100, null);
        HashNode<String, Integer> differentValue = new HashNode<>(1, "key", 200, null);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, differentKey);
        assertNotEquals(first, differentValue);
        assertNotEquals(first, "not-an-entry");
    }
}