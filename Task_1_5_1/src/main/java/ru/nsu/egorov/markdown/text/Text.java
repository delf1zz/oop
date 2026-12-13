package ru.nsu.egorov.markdown.text;

import java.util.Objects;
import ru.nsu.egorov.markdown.Element;

/**
 * Базовый строковый элемент Markdown и набор его внутристрочных стилей форматирования.
 */
public class Text extends Element {

    private final String content;

    /**
     * Создаёт простой текстовый элемент.
     *
     * @param content содержимое текста
     * @throws IllegalArgumentException если текст равен {@code null}
     */
    public Text(String content) {
        if (content == null) {
            throw new IllegalArgumentException("Text content must not be null");
        }
        this.content = content;
    }

    /**
     * Преобразует произвольный объект в {@link Element}.
     * Если передан {@link Element}, возвращает его без изменений, иначе оборачивает в {@link Text}.
     *
     * @param value исходный объект или элемент
     * @return элемент Markdown
     * @throws IllegalArgumentException если {@code value} равен {@code null}
     */
    public static Element fromObject(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("Value must not be null");
        }
        if (value instanceof Element element) {
            return element;
        }
        return new Text(String.valueOf(value));
    }

    /**
     * Возвращает исходное текстовое содержимое.
     *
     * @return строка текста
     */
    public String getContent() {
        return content;
    }

    @Override
    public String toMarkdown() {
        return content;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Text other = (Text) obj;
        return Objects.equals(content, other.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content);
    }

    /**
     * Текст с полужирным выделением ({@code **text**}).
     */
    public static class Bold extends Text {

        /**
         * Создаёт полужирный текст из строки.
         *
         * @param content содержимое текста
         */
        public Bold(String content) {
            super(content);
        }

        /**
         * Создаёт полужирный текст поверх другого элемента.
         *
         * @param element вложенный элемент
         */
        public Bold(Element element) {
            super(validateElement(element).toMarkdown());
        }

        @Override
        public String toMarkdown() {
            return "**" + getContent() + "**";
        }
    }

    /**
     * Текст курсивом ({@code *text*}).
     */
    public static class Italic extends Text {

        /**
         * Создаёт курсивный текст из строки.
         *
         * @param content содержимое текста
         */
        public Italic(String content) {
            super(content);
        }

        /**
         * Создаёт курсивный текст поверх другого элемента.
         *
         * @param element вложенный элемент
         */
        public Italic(Element element) {
            super(validateElement(element).toMarkdown());
        }

        @Override
        public String toMarkdown() {
            return "*" + getContent() + "*";
        }
    }

    /**
     * Зачёркнутый текст ({@code ~~text~~}).
     */
    public static class Strikethrough extends Text {

        /**
         * Создаёт зачёркнутый текст из строки.
         *
         * @param content содержимое текста
         */
        public Strikethrough(String content) {
            super(content);
        }

        /**
         * Создаёт зачёркнутый текст поверх другого элемента.
         *
         * @param element вложенный элемент
         */
        public Strikethrough(Element element) {
            super(validateElement(element).toMarkdown());
        }

        @Override
        public String toMarkdown() {
            return "~~" + getContent() + "~~";
        }
    }

    /**
     * Однострочный фрагмент кода ({@code `code`}).
     */
    public static class InlineCode extends Text {

        /**
         * Создаёт однострочный код из строки.
         *
         * @param content фрагмент кода
         */
        public InlineCode(String content) {
            super(content);
        }

        @Override
        public String toMarkdown() {
            return "`" + getContent() + "`";
        }
    }

    private static Element validateElement(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("Wrapped element must not be null");
        }
        return element;
    }
}