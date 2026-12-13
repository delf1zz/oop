package ru.nsu.egorov.markdown.block;

import java.util.Objects;
import ru.nsu.egorov.markdown.Element;

/**
 * Многострочный блок исходного кода с опциональной подсветкой синтаксиса.
 */
public class CodeBlock extends Element {

    private final String language;
    private final String code;

    private CodeBlock(String language, String code) {
        this.language = language;
        this.code = code;
    }

    @Override
    public String toMarkdown() {
        return "```" + language + "\n" + code + "\n```";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof CodeBlock other)) {
            return false;
        }
        return Objects.equals(language, other.language) && Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(language, code);
    }

    /**
     * Строитель блока кода.
     */
    public static class Builder {

        private String language = "";
        private final StringBuilder codeBuilder = new StringBuilder();

        /**
         * Задаёт язык программирования для подсветки синтаксиса.
         *
         * @param language название языка (например, {@code "java"})
         * @return текущий экземпляр строителя
         */
        public Builder withLanguage(String language) {
            this.language = language == null ? "" : language;
            return this;
        }

        /**
         * Добавляет строку кода в блок.
         *
         * @param line строка кода
         * @return текущий экземпляр строителя
         * @throws IllegalArgumentException если строка равна {@code null}
         */
        public Builder addLine(String line) {
            if (line == null) {
                throw new IllegalArgumentException("Code line must not be null");
            }
            if (!codeBuilder.isEmpty()) {
                codeBuilder.append("\n");
            }
            codeBuilder.append(line);
            return this;
        }

        /**
         * Создаёт готовый блок кода.
         *
         * @return экземпляр {@link CodeBlock}
         */
        public CodeBlock build() {
            return new CodeBlock(language, codeBuilder.toString());
        }
    }
}