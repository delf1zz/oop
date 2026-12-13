package ru.nsu.egorov.markdown.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TextElementsTest {

    @Test
    void textStylesAndNestingWorkCorrectly() {
        Text plain = new Text("hello");
        assertEquals("hello", plain.toMarkdown());

        Text.Bold bold = new Text.Bold("bold");
        assertEquals("**bold**", bold.toMarkdown());

        Text.Italic italic = new Text.Italic("italic");
        assertEquals("*italic*", italic.toMarkdown());

        Text.Strikethrough strike = new Text.Strikethrough("strike");
        assertEquals("~~strike~~", strike.toMarkdown());

        Text.InlineCode code = new Text.InlineCode("int x = 1;");
        assertEquals("`int x = 1;`", code.toMarkdown());

        Text.Bold nested = new Text.Bold(new Text.Italic("both"));
        assertEquals("***both***", nested.toMarkdown());

        Text.Italic nestedItalic = new Text.Italic(plain);
        assertEquals("*hello*", nestedItalic.toMarkdown());

        Text.Strikethrough nestedStrike = new Text.Strikethrough(plain);
        assertEquals("~~hello~~", nestedStrike.toMarkdown());

        assertSame(plain, Text.fromObject(plain));
        assertEquals(new Text("42"), Text.fromObject(42));
    }

    @Test
    void textEqualsAndHashCodeDistinguishSubtypes() {
        Text plain = new Text("same");
        Text plainCopy = new Text("same");
        assertEquals(plain, plain);
        assertEquals(plain, plainCopy);
        assertEquals(plain.hashCode(), plainCopy.hashCode());

        Text.Bold bold = new Text.Bold("same");
        assertNotEquals(plain, bold);
        assertNotEquals(plain, null);
        assertNotEquals(plain, "same");
    }

    @Test
    void linkAndImageWorkCorrectly() {
        Link link1 = new Link("NSU", "https://nsu.ru");
        Link linkCopy = new Link("NSU", "https://nsu.ru");
        assertEquals("[NSU](https://nsu.ru)", link1.toMarkdown());
        assertEquals(link1, link1);
        assertEquals(link1, linkCopy);
        assertEquals(link1.hashCode(), linkCopy.hashCode());

        Link link2 = new Link(new Text.Bold("NSU"), "https://nsu.ru");
        assertEquals("[**NSU**](https://nsu.ru)", link2.toMarkdown());
        assertNotEquals(link1, link2);
        assertNotEquals(link1, new Link("NSU", "https://example.com"));
        assertNotEquals(link1, "link");

        Image img1 = new Image("Logo", "logo.png");
        Image imgCopy = new Image("Logo", "logo.png");
        assertEquals("![Logo](logo.png)", img1.toMarkdown());
        assertEquals(img1, img1);
        assertEquals(img1, imgCopy);
        assertEquals(img1.hashCode(), imgCopy.hashCode());
        assertNotEquals(img1, new Image("Other", "logo.png"));
        assertNotEquals(img1, new Image("Logo", "other.png"));
        assertNotEquals(img1, "img");
    }

    @Test
    void invalidArgumentsThrowExceptions() {
        assertThrows(IllegalArgumentException.class, () -> new Text(null));
        assertThrows(IllegalArgumentException.class, () -> Text.fromObject(null));
        assertThrows(IllegalArgumentException.class, () -> new Text.Bold((String) null));
        assertThrows(IllegalArgumentException.class, () -> new Text.Bold((Text) null));
        assertThrows(IllegalArgumentException.class, () -> new Link((Text) null, "url"));
        assertThrows(IllegalArgumentException.class, () -> new Link("text", null));
        assertThrows(IllegalArgumentException.class, () -> new Image(null, "url"));
        assertThrows(IllegalArgumentException.class, () -> new Image("alt", null));
    }
}