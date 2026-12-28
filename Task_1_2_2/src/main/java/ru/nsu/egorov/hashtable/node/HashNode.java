package ru.nsu.egorov.hashtable.node;

import java.util.Objects;
import ru.nsu.egorov.hashtable.Entry;

/**
 * Узел односвязного списка для разрешения коллизий методом цепочек.
 *
 * @param <K> тип ключа
 * @param <V> тип значения
 */
public class HashNode<K, V> implements Entry<K, V> {

    private final int hash;
    private final K key;
    private V value;
    private HashNode<K, V> next;

    /**
     * Создаёт новый узел цепочки.
     *
     * @param hash предвычисленный хеш-код ключа
     * @param key ключ
     * @param value значение
     * @param next ссылка на следующий узел в бакете
     */
    public HashNode(int hash, K key, V value, HashNode<K, V> next) {
        this.hash = hash;
        this.key = key;
        this.value = value;
        this.next = next;
    }

    /**
     * Возвращает хеш-код ключа.
     *
     * @return хеш-код
     */
    public int getHash() {
        return hash;
    }

    @Override
    public K getKey() {
        return key;
    }

    @Override
    public V getValue() {
        return value;
    }

    /**
     * Обновляет значение в узле.
     *
     * @param value новое значение
     */
    public void setValue(V value) {
        this.value = value;
    }

    /**
     * Возвращает следующий узел в цепочке коллизий.
     *
     * @return следующий узел или {@code null}
     */
    public HashNode<K, V> getNext() {
        return next;
    }

    /**
     * Устанавливает ссылку на следующий узел в цепочке.
     *
     * @param next следующий узел
     */
    public void setNext(HashNode<K, V> next) {
        this.next = next;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Entry<?, ?> other)) {
            return false;
        }
        return Objects.equals(key, other.getKey()) && Objects.equals(value, other.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key) ^ Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return key + "=" + value;
    }
}