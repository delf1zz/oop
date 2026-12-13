package ru.nsu.egorov.markdown.text;

import java.util.Objects;
import ru.nsu.egorov.markdown.Element;

/**
 * Изображение в формате Markdown ({@code ![alt](url)}).
 */
public class Image extends Element {

    private final String altText;
    private final String url;

    /**
     * Создаёт элемент изображения.
     *
     * @param altText альтернативный текст
     * @param url путь или URL изображения
     * @throws IllegalArgumentException если параметры равны {@code null}
     */
    public Image(String altText, String url) {
        if (altText == null || url == null) {
            throw new IllegalArgumentException("Image altText and url must not be null");
        }
        this.altText = altText;
        this.url = url;
    }

    @Override
    public String toMarkdown() {
        return "![" + altText + "](" + url + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Image other)) {
            return false;
        }
        return Objects.equals(altText, other.altText) && Objects.equals(url, other.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(altText, url);
    }
}