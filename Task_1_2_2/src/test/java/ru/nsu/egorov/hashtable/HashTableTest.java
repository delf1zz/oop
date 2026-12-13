package ru.nsu.egorov.hashtable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import ru.nsu.egorov.hashtable.resize.ResizePolicy;

class HashTableTest {

    private static final class CollidingKey {

        private final int id;

        CollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof CollidingKey that)) {
                return false;
            }
            return id == that.id;
        }

        @Override
        public String toString() {
            return "K" + id;
        }
    }

    @Test
    void nullPolicyThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new HashTable<String, Integer>(null));
    }

    @Test
    void basicPutGetUpdateAndContainsWorkCorrectly() {
        HashTable<String, Number> table = new HashTable<>();
        assertTrue(table.isEmpty());
        assertEquals(0, table.size());

        assertNull(table.put("one", 1));
        assertEquals(1, table.size());
        assertFalse(table.isEmpty());
        assertTrue(table.containsKey("one"));
        assertFalse(table.containsKey("two"));
        assertEquals(1, table.get("one"));
        assertNull(table.get("two"));

        assertEquals(1, table.update("one", 1.0));
        assertEquals(1.0, table.get("one"));
        assertEquals(1.0, table.put("one", 2));
        assertEquals(2, table.get("one"));
        assertEquals(1, table.size());

        assertThrows(NoSuchElementException.class, () -> table.update("missing", 5));
    }

    @Test
    void nullKeysAndValuesAreSupported() {
        HashTable<String, String> table = new HashTable<>();

        assertNull(table.put(null, "nullValue"));
        assertNull(table.put("nullKey", null));

        assertTrue(table.containsKey(null));
        assertTrue(table.containsKey("nullKey"));
        assertEquals("nullValue", table.get(null));
        assertNull(table.get("nullKey"));

        assertEquals("nullValue", table.remove(null));
        assertFalse(table.containsKey(null));
        assertTrue(table.remove("nullKey", null));
        assertTrue(table.isEmpty());
    }

    @Test
    void collisionsAndChainRemovalWorkCorrectly() {
        HashTable<CollidingKey, String> table = new HashTable<>(new ResizePolicy(8, 0.75));
        CollidingKey k1 = new CollidingKey(1);
        CollidingKey k2 = new CollidingKey(2);
        CollidingKey k3 = new CollidingKey(3);
        CollidingKey missing = new CollidingKey(4);

        table.put(k1, "v1");
        table.put(k2, "v2");
        table.put(k3, "v3");

        int iteratedCount = 0;
        for (Entry<CollidingKey, String> ignored : table) {
            iteratedCount++;
        }
        assertEquals(3, iteratedCount);

        assertEquals("v1", table.get(k1));
        assertEquals("v2", table.get(k2));
        assertEquals("v3", table.get(k3));
        assertNull(table.get(missing));

        assertFalse(table.remove(missing, "v1"));
        assertFalse(table.remove(k2, "wrong"));
        assertNull(table.remove(missing));

        assertTrue(table.remove(k2, "v2"));
        assertEquals(2, table.size());
        assertEquals("v1", table.get(k1));
        assertEquals("v3", table.get(k3));

        assertEquals("v3", table.remove(k3));
        assertEquals("v1", table.remove(k1));
        assertTrue(table.isEmpty());
    }

    @Test
    void resizeExpandAndShrinkPreserveAllEntries() {
        HashTable<Integer, String> table = new HashTable<>(new ResizePolicy(4, 0.75));
        for (int i = 0; i < 40; i++) {
            table.put(i, "val" + i);
        }
        assertEquals(40, table.size());
        for (int i = 0; i < 40; i++) {
            assertEquals("val" + i, table.get(i));
        }

        for (int i = 0; i < 38; i++) {
            assertEquals("val" + i, table.remove(i));
        }
        assertEquals(2, table.size());
        assertEquals("val38", table.get(38));
        assertEquals("val39", table.get(39));
        assertFalse(table.remove(22, "val38"));

        table.clear();
        table.clear();
        assertTrue(table.isEmpty());
    }

    @Test
    void iteratorAndConcurrentModificationWorkCorrectly() {
        HashTable<String, Integer> table = new HashTable<>();
        assertFalse(table.iterator().hasNext());
        assertThrows(NoSuchElementException.class, () -> table.iterator().next());

        table.put("a", 1);
        table.put("b", 2);
        table.put("c", 3);

        Map<String, Integer> collected = new HashMap<>();
        for (Entry<String, Integer> entry : table) {
            collected.put(entry.getKey(), entry.getValue());
        }
        assertEquals(Map.of("a", 1, "b", 2, "c", 3), collected);

        Iterator<Entry<String, Integer>> it = table.iterator();
        assertTrue(it.hasNext());
        table.put("d", 4);
        assertThrows(ConcurrentModificationException.class, it::hasNext);
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void equalsHashCodeAndToStringWorkCorrectly() {
        HashTable<String, Integer> first = new HashTable<>();
        HashTable<String, Integer> second = new HashTable<>();

        assertEquals("{}", first.toString());
        assertEquals(first, first);
        assertEquals(first, second);
        assertNotEquals(first, "not-a-table");

        first.put("x", 10);
        first.put("y", 20);
        second.put("y", 20);
        second.put("x", 10);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertTrue(first.toString().contains("x=10"));
        assertTrue(first.toString().contains("y=20"));

        second.update("y", 99);
        assertNotEquals(first, second);

        second.remove("y");
        assertNotEquals(first, second);

        second.put("z", 20);
        assertNotEquals(first, second);
    }
}