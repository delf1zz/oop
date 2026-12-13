package ru.nsu.egorov.markdown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.nsu.egorov.markdown.block.Heading;
import ru.nsu.egorov.markdown.text.Text;

class DocumentTest {

    @Test
    void documentSerializesAndComparesCorrectly() {
        Document doc1 = new Document.Builder()
                .addElement(new Heading(1, "Title"))
                .addElement(new Text("Paragraph"))
                .build();

        Document doc2 = new Document.Builder()
                .addElement(new Heading(1, "Title"))
                .addElement(new Text("Paragraph"))
                .build();

        Document other = new Document.Builder()
                .addElement(new Text("Other"))
                .build();

        assertEquals("# Title\n\nParagraph", doc1.toString());
        assertEquals(List.of(new Heading(1, "Title"), new Text("Paragraph")), doc1.getElements());
        assertEquals(doc1, doc1);
        assertEquals(doc1, doc2);
        assertEquals(doc1.hashCode(), doc2.hashCode());
        assertNotEquals(doc1, other);
        assertNotEquals(doc1, "not-a-document");
    }

    @Test
    void nullElementThrowsException() {
        Document.Builder builder = new Document.Builder();
        assertThrows(IllegalArgumentException.class, () -> builder.addElement(null));
    }
}