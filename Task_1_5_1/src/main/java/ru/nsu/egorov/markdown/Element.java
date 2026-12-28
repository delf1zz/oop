package ru.nsu.egorov.markdown;

/**
 * Базовый абстрактный класс для всех элементов разметки Markdown.
 */
public abstract class Element {

    /**
     * Сериализует элемент в строку формата Markdown.
     *
     * @return строковое представление элемента в формате Markdown
     */
    public abstract String toMarkdown();

    @Override
    public String toString() {
        return toMarkdown();
    }

    @Override
    public abstract boolean equals(Object obj);

    @Override
    public abstract int hashCode();
}