package ru.nsu.egorov.markdown.block;

import java.util.Objects;
import ru.nsu.egorov.markdown.Element;
import ru.nsu.egorov.markdown.text.Text;

/**
 * Заголовок Markdown уровней от 1 до 6.
 */
public class Heading extends Element {

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 6;

    private final int level;
    private final Element content;

    /**
     * Создаёт заголовок указанного уровня из строки.
     *
     * @param level уровень заголовка (от 1 до 6)
     * @param text текст заголовка
     */
    public Heading(int level, String text) {
        this(level, new Text(text));
    }

    /**
     * Создаёт заголовок указанного уровня из элемента.
     *
     * @param level уровень заголовка (от 1 до 6)
     * @param content содержимое заголовка
     * @throws IllegalArgumentException если уровень вне диапазона [1, 6] или содержимое {@code null}
     */
    public Heading(int level, Element content) {
        if (level < MIN_LEVEL || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Heading level must be between 1 and 6");
        }
        if (content == null) {
            throw new IllegalArgumentException("Heading content must not be null");
        }
        this.level = level;
        this.content = content;
    }

    @Override
    public String toMarkdown() {
        return "#".repeat(level) + " " + content.toMarkdown();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Heading other)) {
            return false;
        }
        return level == other.level && Objects.equals(content, other.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(level, content);
    }
}