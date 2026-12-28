package ru.nsu.egorov.markdown.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ru.nsu.egorov.markdown.Element;
import ru.nsu.egorov.markdown.text.Text;

/**
 * Список задач (чек-лист) в формате GitHub Flavored Markdown.
 */
public class TaskList extends Element {

    /**
     * Отдельный пункт списка задач с признаком выполнения.
     */
    public static class TaskItem extends Element {

        private final boolean completed;
        private final Element content;

        /**
         * Создаёт пункт задачи.
         *
         * @param completed статус выполнения
         * @param content содержимое пункта
         */
        public TaskItem(boolean completed, Object content) {
            this.completed = completed;
            this.content = Text.fromObject(content);
        }

        @Override
        public String toMarkdown() {
            String marker = completed ? "- [x] " : "- [ ] ";
            return marker + content.toMarkdown();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof TaskItem other)) {
                return false;
            }
            return completed == other.completed && Objects.equals(content, other.content);
        }

        @Override
        public int hashCode() {
            return Objects.hash(completed, content);
        }
    }

    private final List<TaskItem> tasks;

    private TaskList(List<TaskItem> tasks) {
        this.tasks = Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    @Override
    public String toMarkdown() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(tasks.get(i).toMarkdown());
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TaskList other)) {
            return false;
        }
        return Objects.equals(tasks, other.tasks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tasks);
    }

    /**
     * Строитель списка задач.
     */
    public static class Builder {

        private final List<TaskItem> tasks = new ArrayList<>();

        /**
         * Добавляет задачу в список.
         *
         * @param completed {@code true}, если задача выполнена
         * @param content текст или элемент описания задачи
         * @return текущий экземпляр строителя
         */
        public Builder addTask(boolean completed, Object content) {
            tasks.add(new TaskItem(completed, content));
            return this;
        }

        /**
         * Создаёт готовый список задач.
         *
         * @return экземпляр {@link TaskList}
         */
        public TaskList build() {
            return new TaskList(tasks);
        }
    }
}