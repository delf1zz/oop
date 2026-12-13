package ru.nsu.egorov.markdown.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.egorov.markdown.text.Text;

class BlockElementsTest {

    @Test
    void headingSerializesAndComparesCorrectly() {
        Heading h1 = new Heading(1, "Intro");
        Heading h3 = new Heading(3, new Text.Bold("Sub"));
        Heading h1Copy = new Heading(1, "Intro");

        assertEquals("# Intro", h1.toMarkdown());
        assertEquals("### **Sub**", h3.toMarkdown());
        assertEquals(h1, h1);
        assertEquals(h1, h1Copy);
        assertEquals(h1.hashCode(), h1Copy.hashCode());
        assertNotEquals(h1, new Heading(2, "Intro"));
        assertNotEquals(h1, new Heading(1, "Other"));
        assertNotEquals(h1, "heading");

        assertThrows(IllegalArgumentException.class, () -> new Heading(0, "Bad"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, "Bad"));
        assertThrows(IllegalArgumentException.class, () -> new Heading(1, (Text) null));
    }

    @Test
    void quoteSerializesAndComparesCorrectly() {
        Quote quote1 = new Quote.Builder()
                .addLine("First line\nSecond line")
                .addLine(new Text.Italic("Author"))
                .build();
        Quote quoteCopy = new Quote.Builder()
                .addLine("First line\nSecond line")
                .addLine(new Text.Italic("Author"))
                .build();
        Quote other = new Quote.Builder().addLine("Other").build();

        assertEquals("> First line\n> Second line\n> *Author*", quote1.toMarkdown());
        assertEquals(quote1, quote1);
        assertEquals(quote1, quoteCopy);
        assertEquals(quote1.hashCode(), quoteCopy.hashCode());
        assertNotEquals(quote1, other);
        assertNotEquals(quote1, "quote");
    }

    @Test
    void codeBlockSerializesAndComparesCorrectly() {
        CodeBlock javaBlock = new CodeBlock.Builder()
                .withLanguage("java")
                .addLine("int a = 1;")
                .addLine("System.out.println(a);")
                .build();
        CodeBlock plainBlock = new CodeBlock.Builder()
                .withLanguage(null)
                .addLine("echo hi")
                .build();
        CodeBlock copy = new CodeBlock.Builder()
                .withLanguage("java")
                .addLine("int a = 1;\nSystem.out.println(a);")
                .build();

        assertEquals("```java\nint a = 1;\nSystem.out.println(a);\n```", javaBlock.toMarkdown());
        assertEquals("```\necho hi\n```", plainBlock.toMarkdown());
        assertEquals(javaBlock, javaBlock);
        assertEquals(javaBlock, copy);
        assertEquals(javaBlock.hashCode(), copy.hashCode());
        assertNotEquals(javaBlock, plainBlock);
        assertNotEquals(javaBlock, new CodeBlock.Builder().withLanguage("java").build());
        assertNotEquals(javaBlock, "code");

        assertThrows(IllegalArgumentException.class, () -> new CodeBlock.Builder().addLine(null));
    }

    @Test
    void markdownListAndTaskListWorkCorrectly() {
        MarkdownList nested = new MarkdownList.Builder()
                .setOrdered(false)
                .addItem("Sub A")
                .addItem("Sub B")
                .build();
        MarkdownList ordered = new MarkdownList.Builder()
                .setOrdered(true)
                .addItem("First")
                .addItem(nested)
                .build();
        MarkdownList orderedCopy = new MarkdownList.Builder()
                .setOrdered(true)
                .addItem("First")
                .addItem(nested)
                .build();

        assertEquals("1. First\n2. - Sub A\n  - Sub B", ordered.toMarkdown());
        assertEquals(ordered, ordered);
        assertEquals(ordered, orderedCopy);
        assertEquals(ordered.hashCode(), orderedCopy.hashCode());
        assertNotEquals(ordered, nested);
        assertNotEquals(ordered, new MarkdownList.Builder().setOrdered(true).build());
        assertNotEquals(ordered, "list");

        TaskList tasks = new TaskList.Builder()
                .addTask(true, "Design hierarchy")
                .addTask(false, new Text.Bold("Write tests"))
                .build();
        TaskList tasksCopy = new TaskList.Builder()
                .addTask(true, "Design hierarchy")
                .addTask(false, new Text.Bold("Write tests"))
                .build();

        assertEquals("- [x] Design hierarchy\n- [ ] **Write tests**", tasks.toMarkdown());
        assertEquals(tasks, tasks);
        assertEquals(tasks, tasksCopy);
        assertEquals(tasks.hashCode(), tasksCopy.hashCode());
        assertNotEquals(tasks, new TaskList.Builder().build());
        assertNotEquals(tasks, "tasks");

        TaskList.TaskItem item1 = new TaskList.TaskItem(true, "A");
        assertEquals(item1, item1);
        assertNotEquals(item1, new TaskList.TaskItem(false, "A"));
        assertNotEquals(item1, new TaskList.TaskItem(true, "B"));
        assertNotEquals(item1, "item");
    }
}