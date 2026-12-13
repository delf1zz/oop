package ru.nsu.egorov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.nsu.egorov.expression.Expression;
import ru.nsu.egorov.parser.ExpressionParser;

/**
 * Юнит-тесты для синтаксического анализатора ExpressionParser.
 */
class ExpressionParserTest {

    @Test
    @DisplayName("Успешный парсинг выражений со скобками, переменных и чисел")
    void testValidExpressionsWithParentheses() {
        ExpressionParser parser = new ExpressionParser();

        assertEquals("(x+2)", parser.parse("(x+2)").print());
        assertEquals("(5-3)", parser.parse("(5-3)").print());
        assertEquals("(2*y)", parser.parse("(2*y)").print());
        assertEquals("(8/4)", parser.parse("(8/4)").print());
        assertEquals("(x+3.14)", parser.parse("(x+3.14)").print());
        assertEquals("42", parser.parse("42").print());
        assertEquals("varName", parser.parse("varName").print());
    }

    @Test
    @DisplayName("Парсинг выражений без скобок с учетом приоритета операций")
    void testExpressionsWithoutParenthesesAndPrecedence() {
        ExpressionParser parser = new ExpressionParser();

        Expression precedence = parser.parse("2 + 3 * x - 4 / 2");
        assertEquals("((2+(3*x))-(4/2))", precedence.print());
        assertEquals(12.0, precedence.eval("x = 4"));

        Expression leftAssocSub = parser.parse("10 - 3 - 2");
        assertEquals("((10-3)-2)", leftAssocSub.print());
        assertEquals(5.0, leftAssocSub.eval(""));

        Expression leftAssocDiv = parser.parse("24 / 6 / 2");
        assertEquals("((24/6)/2)", leftAssocDiv.print());
        assertEquals(2.0, leftAssocDiv.eval(""));

        Expression mixed = parser.parse("(x + 1) * (y - 2) + 3");
        assertEquals("(((x+1)*(y-2))+3)", mixed.print());
        assertEquals(11.0, mixed.eval("x = 1; y = 6"));
    }

    @Test
    @DisplayName("Покрытие ошибок валидации входной строки")
    void testBlankAndNullInputs() {
        ExpressionParser parser = new ExpressionParser();

        assertThrows(IllegalArgumentException.class, () -> parser.parse(null));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("   "));
    }

    @Test
    @DisplayName("Покрытие синтаксических ошибок в выражениях")
    void testSyntaxErrors() {
        ExpressionParser parser = new ExpressionParser();

        assertThrows(IllegalArgumentException.class, () -> parser.parse("(1?2)"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("("));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("(1"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("(1+2"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("(1+2]"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("(1+2)extra"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("(+2)"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("2 +"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("3 *"));
    }
}