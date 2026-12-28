package ru.nsu.egorov.markdown.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import ru.nsu.egorov.markdown.Element;
import ru.nsu.egorov.markdown.text.Text;

/**
 * Блок цитаты Markdown ({@code > ...}).
 */
public class Quote extends Element {

    private final List<Element> lines;

    private Quote(List<Element> lines) {
        this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
    }

    @Override
    public String toMarkdown() {
        return lines.stream()
                .map(Element::toMarkdown)
                .flatMap(str -> str.lines())
                .map(line -> "> " + line)
                .collect(Collectors.joining("\n"));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Quote other)) {
            return false;
        }
        return Objects.equals(lines, other.lines);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lines);
    }

    /**
     * Строитель блока цитаты.
     */
    public static class Builder {

        private final List<Element> lines = new ArrayList<>();

        /**
         * Добавляет строку или элемент в цитату.
         *
         * @param item текст или элемент Markdown
         * @return текущий экземпляр строителя
         */
        public Builder addLine(Object item) {
            lines.add(Text.fromObject(item));
            return this;
        }

        /**
         * Создаёт готовый блок цитаты.
         *
         * @return экземпляр {@link Quote}
         */
        public Quote build() {
            return new Quote(lines);
        }
    }
}