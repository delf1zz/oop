package ru.nsu.egorov.markdown.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ru.nsu.egorov.markdown.Element;
import ru.nsu.egorov.markdown.text.Text;

/**
 * Нумерованный или маркированный список элементов Markdown.
 */
public class MarkdownList extends Element {

    private final boolean ordered;
    private final List<Element> items;

    private MarkdownList(boolean ordered, List<Element> items) {
        this.ordered = ordered;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
    }

    @Override
    public String toMarkdown() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            String prefix = ordered ? (i + 1) + ". " : "- ";
            String itemMarkdown = items.get(i).toMarkdown().replace("\n", "\n  ");
            sb.append(prefix).append(itemMarkdown);
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof MarkdownList other)) {
            return false;
        }
        return ordered == other.ordered && Objects.equals(items, other.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ordered, items);
    }

    /**
     * Строитель списков Markdown.
     */
    public static class Builder {

        private boolean ordered;
        private final List<Element> items = new ArrayList<>();

        /**
         * Задаёт тип списка: нумерованный или маркированный.
         *
         * @param ordered {@code true} для нумерованного списка, {@code false} для маркированного
         * @return текущий экземпляр строителя
         */
        public Builder setOrdered(boolean ordered) {
            this.ordered = ordered;
            return this;
        }

        /**
         * Добавляет пункт в список.
         *
         * @param item текст или элемент Markdown (включая вложенные списки)
         * @return текущий экземпляр строителя
         */
        public Builder addItem(Object item) {
            items.add(Text.fromObject(item));
            return this;
        }

        /**
         * Создаёт готовый список.
         *
         * @return экземпляр {@link MarkdownList}
         */
        public MarkdownList build() {
            return new MarkdownList(ordered, items);
        }
    }
}