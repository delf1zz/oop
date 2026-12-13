package ru.nsu.egorov.markdown;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Корневой контейнер документа Markdown, объединяющий произвольные блоки и элементы.
 */
public class Document extends Element {

    private final List<Element> elements;

    private Document(List<Element> elements) {
        this.elements = Collections.unmodifiableList(new ArrayList<>(elements));
    }

    /**
     * Возвращает неизменяемый список элементов документа.
     *
     * @return список элементов
     */
    public List<Element> getElements() {
        return elements;
    }

    @Override
    public String toMarkdown() {
        return elements.stream()
                .map(Element::toMarkdown)
                .collect(Collectors.joining("\n\n"));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Document other)) {
            return false;
        }
        return Objects.equals(elements, other.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(elements);
    }

    /**
     * Строитель для пошагового формирования документа Markdown.
     */
    public static class Builder {

        private final List<Element> elements = new ArrayList<>();

        /**
         * Добавляет элемент в конец документа.
         *
         * @param element элемент Markdown
         * @return текущий экземпляр строителя
         * @throws IllegalArgumentException если элемент равен {@code null}
         */
        public Builder addElement(Element element) {
            if (element == null) {
                throw new IllegalArgumentException("Element must not be null");
            }
            elements.add(element);
            return this;
        }

        /**
         * Создаёт готовый экземпляр {@link Document}.
         *
         * @return собранный документ
         */
        public Document build() {
            return new Document(elements);
        }
    }
}