package ru.nsu.egorov.hashtable;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import ru.nsu.egorov.hashtable.node.HashNode;
import ru.nsu.egorov.hashtable.resize.ResizePolicy;

/**
 * Параметризованная хеш-таблица с разрешением коллизий методом цепочек.
 *
 * @param <K> тип ключей
 * @param <V> тип значений
 */
public class HashTable<K, V> implements Iterable<Entry<K, V>> {

    private final ResizePolicy resizePolicy;
    private HashNode<K, V>[] buckets;
    private int size;
    private int modCount;

    /**
     * Создаёт пустую хеш-таблицу с настройками по умолчанию.
     */
    public HashTable() {
        this(new ResizePolicy());
    }

    /**
     * Создаёт пустую хеш-таблицу с указанной политикой изменения размера.
     *
     * @param resizePolicy политика управления ёмкостью
     * @throws IllegalArgumentException если {@code resizePolicy} равна {@code null}
     */
    @SuppressWarnings("unchecked")
    public HashTable(ResizePolicy resizePolicy) {
        if (resizePolicy == null) {
            throw new IllegalArgumentException("ResizePolicy must not be null");
        }
        this.resizePolicy = resizePolicy;
        this.buckets = (HashNode<K, V>[]) new HashNode[resizePolicy.initialCapacity()];
    }

    /**
     * Возвращает количество элементов в таблице.
     *
     * @return количество пар ключ-значение
     */
    public int size() {
        return size;
    }

    /**
     * Проверяет, пуста ли хеш-таблица.
     *
     * @return {@code true}, если в таблице нет элементов
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Добавляет пару ключ-значение или заменяет значение, если ключ уже существует.
     *
     * @param key ключ
     * @param value значение
     * @return предыдущее значение, связанное с ключом, или {@code null}
     */
    public V put(K key, V value) {
        HashNode<K, V> existing = findNode(key);
        if (existing != null) {
            V oldValue = existing.getValue();
            existing.setValue(value);
            return oldValue;
        }
        if (resizePolicy.shouldExpand(size + 1, buckets.length)) {
            resize(resizePolicy.expandedCapacity(buckets.length));
        }
        int hash = computeHash(key);
        int index = bucketIndex(hash, buckets.length);
        buckets[index] = new HashNode<>(hash, key, value, buckets[index]);
        size++;
        modCount++;
        return null;
    }

    /**
     * Обновляет значение по существующему ключу.
     *
     * @param key ключ
     * @param value новое значение
     * @return предыдущее значение
     * @throws NoSuchElementException если ключ отсутствует в таблице
     */
    public V update(K key, V value) {
        HashNode<K, V> existing = findNode(key);
        if (existing == null) {
            throw new NoSuchElementException("Key not found: " + key);
        }
        V oldValue = existing.getValue();
        existing.setValue(value);
        return oldValue;
    }

    /**
     * Возвращает значение по ключу.
     *
     * @param key ключ
     * @return значение или {@code null}, если ключ не найден
     */
    public V get(K key) {
        HashNode<K, V> node = findNode(key);
        return node == null ? null : node.getValue();
    }

    /**
     * Проверяет наличие ключа в таблице.
     *
     * @param key ключ
     * @return {@code true}, если ключ присутствует
     */
    public boolean containsKey(K key) {
        return findNode(key) != null;
    }

    /**
     * Удаляет запись по ключу.
     *
     * @param key ключ
     * @return удалённое значение или {@code null}, если ключ отсутствовал
     */
    public V remove(K key) {
        int hash = computeHash(key);
        int index = bucketIndex(hash, buckets.length);
        HashNode<K, V> current = buckets[index];
        HashNode<K, V> prev = null;

        while (current != null) {
            if (current.getHash() == hash && Objects.equals(current.getKey(), key)) {
                unlinkNode(index, prev, current);
                return current.getValue();
            }
            prev = current;
            current = current.getNext();
        }
        return null;
    }

    /**
     * Удаляет пару ключ-значение, только если ключ связан с указанным значением.
     *
     * @param key ключ
     * @param value ожидаемое значение
     * @return {@code true}, если пара была найдена и удалена
     */
    public boolean remove(K key, V value) {
        int hash = computeHash(key);
        int index = bucketIndex(hash, buckets.length);
        HashNode<K, V> current = buckets[index];
        HashNode<K, V> prev = null;

        while (current != null) {
            if (current.getHash() == hash
                    && Objects.equals(current.getKey(), key)
                    && Objects.equals(current.getValue(), value)) {
                unlinkNode(index, prev, current);
                return true;
            }
            prev = current;
            current = current.getNext();
        }
        return false;
    }

    /**
     * Очищает хеш-таблицу и возвращает ёмкость к начальной.
     */
    @SuppressWarnings("unchecked")
    public void clear() {
        if (size > 0) {
            buckets = (HashNode<K, V>[]) new HashNode[resizePolicy.initialCapacity()];
            size = 0;
            modCount++;
        }
    }

    @Override
    public Iterator<Entry<K, V>> iterator() {
        return new HashTableIterator();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HashTable<?, ?> other)) {
            return false;
        }
        if (size != other.size) {
            return false;
        }
        for (Entry<K, V> entry : this) {
            K key = entry.getKey();
            @SuppressWarnings("unchecked")
            HashTable<Object, Object> rawOther = (HashTable<Object, Object>) other;
            if (!rawOther.containsKey(key)
                    || !Objects.equals(entry.getValue(), rawOther.get(key))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = 0;
        for (Entry<K, V> entry : this) {
            result += entry.hashCode();
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        Iterator<Entry<K, V>> it = iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            if (it.hasNext()) {
                sb.append(", ");
            }
        }
        return sb.append("}").toString();
    }

    private HashNode<K, V> findNode(K key) {
        int hash = computeHash(key);
        int index = bucketIndex(hash, buckets.length);
        HashNode<K, V> current = buckets[index];
        while (current != null) {
            if (current.getHash() == hash && Objects.equals(current.getKey(), key)) {
                return current;
            }
            current = current.getNext();
        }
        return null;
    }

    private void unlinkNode(int index, HashNode<K, V> prev, HashNode<K, V> target) {
        if (prev == null) {
            buckets[index] = target.getNext();
        } else {
            prev.setNext(target.getNext());
        }
        size--;
        modCount++;
        if (resizePolicy.shouldShrink(size, buckets.length)) {
            resize(resizePolicy.shrunkCapacity(buckets.length));
        }
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        HashNode<K, V>[] oldBuckets = buckets;
        buckets = (HashNode<K, V>[]) new HashNode[newCapacity];
        for (HashNode<K, V> head : oldBuckets) {
            HashNode<K, V> current = head;
            while (current != null) {
                HashNode<K, V> next = current.getNext();
                int newIndex = bucketIndex(current.getHash(), newCapacity);
                current.setNext(buckets[newIndex]);
                buckets[newIndex] = current;
                current = next;
            }
        }
    }

    private int computeHash(K key) {
        if (key == null) {
            return 0;
        }
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int bucketIndex(int hash, int capacity) {
        return (capacity - 1) & hash;
    }

    private class HashTableIterator implements Iterator<Entry<K, V>> {

        private final int expectedModCount;
        private int bucketIdx;
        private HashNode<K, V> nextNode;

        HashTableIterator() {
            this.expectedModCount = modCount;
            advanceToNextBucket();
        }

        @Override
        public boolean hasNext() {
            checkForComodification();
            return nextNode != null;
        }

        @Override
        public Entry<K, V> next() {
            checkForComodification();
            if (nextNode == null) {
                throw new NoSuchElementException();
            }
            HashNode<K, V> current = nextNode;
            nextNode = current.getNext();
            if (nextNode == null) {
                bucketIdx++;
                advanceToNextBucket();
            }
            return current;
        }

        private void advanceToNextBucket() {
            while (bucketIdx < buckets.length && buckets[bucketIdx] == null) {
                bucketIdx++;
            }
            if (bucketIdx < buckets.length) {
                nextNode = buckets[bucketIdx];
            }
        }

        private void checkForComodification() {
            if (modCount != expectedModCount) {
                throw new ConcurrentModificationException();
            }
        }
    }
}