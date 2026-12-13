package ru.nsu.egorov.hashtable;

/**
 * Представляет пару ключ-значение, хранящуюся в хеш-таблице.
 *
 * @param <K> тип ключа
 * @param <V> тип значения
 */
public interface Entry<K, V> {

    /**
     * Возвращает ключ данной записи.
     *
     * @return ключ
     */
    K getKey();

    /**
     * Возвращает значение, связанное с ключом.
     *
     * @return значение
     */
    V getValue();
}