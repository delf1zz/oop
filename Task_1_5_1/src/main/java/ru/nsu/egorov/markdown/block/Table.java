package ru.nsu.egorov.markdown.block;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ru.nsu.egorov.markdown.Element;
import ru.nsu.egorov.markdown.text.Text;

/**
 * Таблица в формате Markdown с поддержкой выравнивания столбцов и ограничения числа строк.
 */
public class Table extends Element {

    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_RIGHT = 1;
    public static final int ALIGN_CENTER = 2;

    private final List<List<Element>> rows;
    private final List<Integer> alignments;

    private Table(List<List<Element>> rows, List<Integer> alignments) {
        this.rows = Collections.unmodifiableList(rows);
        this.alignments = Collections.unmodifiableList(alignments);
    }

    @Override
    public String toMarkdown() {
        if (rows.isEmpty()) {
            return "";
        }

        int columnCount = computeColumnCount();
        String[][] renderedCells = new String[rows.size()][columnCount];
        int[] columnWidths = new int[columnCount];
        Arrays.fill(columnWidths, 3);

        for (int r = 0; r < rows.size(); r++) {
            List<Element> row = rows.get(r);
            for (int c = 0; c < columnCount; c++) {
                String text = c < row.size() ? row.get(c).toMarkdown() : "";
                renderedCells[r][c] = text;
                columnWidths[c] = Math.max(columnWidths[c], text.length());
            }
        }

        StringBuilder sb = new StringBuilder();
        appendRow(sb, renderedCells[0], columnWidths);
        sb.append("\n");
        appendSeparator(sb, columnWidths);

        for (int r = 1; r < renderedCells.length; r++) {
            sb.append("\n");
            appendRow(sb, renderedCells[r], columnWidths);
        }
        return sb.toString();
    }

    private int computeColumnCount() {
        int maxCols = alignments.size();
        for (List<Element> row : rows) {
            maxCols = Math.max(maxCols, row.size());
        }
        return maxCols;
    }

    private void appendRow(StringBuilder sb, String[] cells, int[] widths) {
        sb.append("|");
        for (int c = 0; c < widths.length; c++) {
            String cell = cells[c];
            int padding = widths[c] - cell.length();
            int alignment = getAlignment(c);
            sb.append(" ");
            if (alignment == ALIGN_RIGHT) {
                sb.append(" ".repeat(padding)).append(cell);
            } else if (alignment == ALIGN_CENTER) {
                int leftPad = padding / 2;
                int rightPad = padding - leftPad;
                sb.append(" ".repeat(leftPad)).append(cell).append(" ".repeat(rightPad));
            } else {
                sb.append(cell).append(" ".repeat(padding));
            }
            sb.append(" |");
        }
    }

    private void appendSeparator(StringBuilder sb, int[] widths) {
        sb.append("|");
        for (int c = 0; c < widths.length; c++) {
            int alignment = getAlignment(c);
            int totalWidth = widths[c] + 2;
            if (alignment == ALIGN_RIGHT) {
                sb.append("-".repeat(totalWidth - 1)).append(":");
            } else if (alignment == ALIGN_CENTER) {
                sb.append(":").append("-".repeat(totalWidth - 2)).append(":");
            } else {
                sb.append("-".repeat(totalWidth));
            }
            sb.append("|");
        }
    }

    private int getAlignment(int columnIndex) {
        if (columnIndex < alignments.size()) {
            return alignments.get(columnIndex);
        }
        return ALIGN_LEFT;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Table other)) {
            return false;
        }
        return Objects.equals(rows, other.rows) && Objects.equals(alignments, other.alignments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, alignments);
    }

    /**
     * Строитель таблицы Markdown.
     */
    public static class Builder {

        private final List<List<Element>> rows = new ArrayList<>();
        private final List<Integer> alignments = new ArrayList<>();
        private int rowLimit = Integer.MAX_VALUE;

        /**
         * Задаёт выравнивание для столбцов таблицы.
         *
         * @param columnAlignments константы {@link Table#ALIGN_LEFT},
         *     {@link Table#ALIGN_RIGHT} или {@link Table#ALIGN_CENTER}
         * @return текущий экземпляр строителя
         * @throws IllegalArgumentException если передана неизвестная константа выравнивания
         */
        public Builder withAlignments(int... columnAlignments) {
            alignments.clear();
            for (int align : columnAlignments) {
                if (align != ALIGN_LEFT && align != ALIGN_RIGHT && align != ALIGN_CENTER) {
                    throw new IllegalArgumentException("Unknown alignment: " + align);
                }
                alignments.add(align);
            }
            return this;
        }

        /**
         * Ограничивает максимальное число строк в таблице (включая заголовок).
         *
         * @param rowLimit максимальное количество строк
         * @return текущий экземпляр строителя
         * @throws IllegalArgumentException если лимит неположительный
         */
        public Builder withRowLimit(int rowLimit) {
            if (rowLimit <= 0) {
                throw new IllegalArgumentException("Row limit must be positive");
            }
            this.rowLimit = rowLimit;
            return this;
        }

        /**
         * Добавляет строку ячеек в таблицу, если не достигнут лимит строк.
         *
         * @param cells элементы или значения ячеек строки
         * @return текущий экземпляр строителя
         */
        public Builder addRow(Object... cells) {
            if (rows.size() >= rowLimit) {
                return this;
            }
            List<Element> row = new ArrayList<>(cells.length);
            for (Object cell : cells) {
                row.add(Text.fromObject(cell));
            }
            rows.add(Collections.unmodifiableList(row));
            return this;
        }

        /**
         * Создаёт готовую таблицу.
         *
         * @return экземпляр {@link Table}
         */
        public Table build() {
            return new Table(new ArrayList<>(rows), new ArrayList<>(alignments));
        }
    }
}