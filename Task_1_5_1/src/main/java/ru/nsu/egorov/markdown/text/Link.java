package ru.nsu.egorov.markdown.text;

import java.util.Objects;
import ru.nsu.egorov.markdown.Element;

/**
 * Гиперссылка в формате Markdown ({@code [text](url)}).
 */
public class Link extends Element {

    private final Element label;
    private final String url;

    /**
     * Создаёт ссылку с текстовой подписью.
     *
     * @param text текст ссылки
     * @param url адрес ссылки
     */
    public Link(String text, String url) {
        this(new Text(text), url);
    }

    /**
     * Создаёт ссылку с произвольным элементом в качестве подписи.
     *
     * @param label элемент подписи
     * @param url адрес ссылки
     * @throws IllegalArgumentException если подпись или адрес равны {@code null}
     */
    public Link(Element label, String url) {
        if (label == null || url == null) {
            throw new IllegalArgumentException("Link label and url must not be null");
        }
        this.label = label;
        this.url = url;
    }

    @Override
    public String toMarkdown() {
        return "[" + label.toMarkdown() + "](" + url + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Link other)) {
            return false;
        }
        return Objects.equals(label, other.label) && Objects.equals(url, other.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, url);
    }
}