package ru.nsu.egorov.markdown.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.egorov.markdown.text.Text;

class TableTest {

    @Test
    void tableMatchesTaskExampleAndSupportsAllAlignments() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT, Table.ALIGN_CENTER)
                .withRowLimit(4)
                .addRow("Index", "Random", "Mid")
                .addRow(1, new Text.Bold("8"), "ok")
                .addRow(2, 2, "x")
                .addRow(3, 9)
                .addRow(4, "Ignored due to row limit")
                .build();

        String expected = String.join("\n",
                "| Index | Random | Mid |",
                "|------:|--------|:---:|",
                "|     1 | **8**  | ok  |",
                "|     2 | 2      |  x  |",
                "|     3 | 9      |     |");

        assertEquals(expected, table.toString());
    }

    @Test
    void emptyTableAndDefaultAlignmentWorkCorrectly() {
        Table empty = new Table.Builder().build();
        assertEquals("", empty.toMarkdown());

        Table noAlignments = new Table.Builder()
                .addRow("A", "B")
                .addRow("1", "2")
                .build();

        String expected = String.join("\n",
                "| A   | B   |",
                "|-----|-----|",
                "| 1   | 2   |");
        assertEquals(expected, noAlignments.toMarkdown());
    }

    @Test
    void tableEqualsHashCodeAndValidationWorkCorrectly() {
        Table t1 = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("H")
                .addRow("V")
                .build();
        Table t2 = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("H")
                .addRow("V")
                .build();
        assertEquals(t1, t1);
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());

        Table diffAlign = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT)
                .addRow("H")
                .addRow("V")
                .build();
        assertNotEquals(t1, diffAlign);

        Table diffRows = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("Other")
                .build();
        assertNotEquals(t1, diffRows);
        assertNotEquals(t1, "table");

        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withAlignments(99));
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withRowLimit(0));
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withRowLimit(-3));
    }
}