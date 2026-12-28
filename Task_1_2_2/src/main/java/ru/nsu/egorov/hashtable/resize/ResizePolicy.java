package ru.nsu.egorov.hashtable.resize;

/**
 * Политика управления ёмкостью массива бакетов хеш-таблицы.
 */
public class ResizePolicy {

    public static final int DEFAULT_INITIAL_CAPACITY = 16;
    public static final double DEFAULT_LOAD_FACTOR = 0.75;
    private static final double SHRINK_FACTOR = 0.25;

    private final int minCapacity;
    private final double loadFactor;

    /**
     * Создаёт политику с параметрами по умолчанию (ёмкость 16, коэффициент загрузки 0.75).
     */
    public ResizePolicy() {
        this(DEFAULT_INITIAL_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    /**
     * Создаёт политику с заданной минимальной ёмкостью и коэффициентом загрузки.
     *
     * @param minCapacity минимальная ёмкость таблицы
     * @param loadFactor коэффициент загрузки в диапазоне (0, 1]
     * @throws IllegalArgumentException если параметры некорректны
     */
    public ResizePolicy(int minCapacity, double loadFactor) {
        if (minCapacity <= 0) {
            throw new IllegalArgumentException("Initial capacity must be positive");
        }
        if (loadFactor <= 0.0 || loadFactor > 1.0 || Double.isNaN(loadFactor)) {
            throw new IllegalArgumentException("Load factor must be in (0, 1]");
        }
        this.minCapacity = minCapacity;
        this.loadFactor = loadFactor;
    }

    /**
     * Возвращает начальную и минимальную ёмкость таблицы.
     *
     * @return минимальная ёмкость
     */
    public int initialCapacity() {
        return minCapacity;
    }

    /**
     * Проверяет необходимость расширения массива бакетов.
     *
     * @param size текущее количество элементов
     * @param capacity текущая ёмкость
     * @return {@code true}, если требуется расширение
     */
    public boolean shouldExpand(int size, int capacity) {
        return size >= (int) (capacity * loadFactor);
    }

    /**
     * Вычисляет новую увеличенную ёмкость.
     *
     * @param currentCapacity текущая ёмкость
     * @return новая ёмкость
     */
    public int expandedCapacity(int currentCapacity) {
        return currentCapacity * 2;
    }

    /**
     * Проверяет необходимость сжатия массива бакетов для экономии памяти.
     *
     * @param size текущее количество элементов
     * @param capacity текущая ёмкость
     * @return {@code true}, если таблицу можно безопасно сжать
     */
    public boolean shouldShrink(int size, int capacity) {
        return capacity > minCapacity && size <= (int) (capacity * SHRINK_FACTOR);
    }

    /**
     * Вычисляет новую уменьшенную ёмкость.
     *
     * @param currentCapacity текущая ёмкость
     * @return новая ёмкость не меньше минимальной
     */
    public int shrunkCapacity(int currentCapacity) {
        return Math.max(minCapacity, currentCapacity / 2);
    }
}