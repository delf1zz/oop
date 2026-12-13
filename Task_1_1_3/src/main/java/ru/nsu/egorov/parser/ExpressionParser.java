package ru.nsu.egorov.parser;

import ru.nsu.egorov.expression.Expression;
import ru.nsu.egorov.expression.Number;
import ru.nsu.egorov.expression.Variable;
import ru.nsu.egorov.expression.operations.Add;
import ru.nsu.egorov.expression.operations.Div;
import ru.nsu.egorov.expression.operations.Mul;
import ru.nsu.egorov.expression.operations.Sub;

/**
 * Синтаксический анализатор для разбора математических выражений
 * с поддержкой стандартного приоритета операций и произвольной расстановки скобок.
 */
public class ExpressionParser {

    private int pos = 0;
    private String src;

    /**
     * Конструктор парсера выражений по умолчанию.
     */
    public ExpressionParser() {
    }

    /**
     * Разбирает строковое представление в иерархию объектов Expression.
     *
     * @param str входная строка выражения
     * @return разобранное выражение
     * @throws IllegalArgumentException если строка пустая или содержит синтаксическую ошибку
     */
    public Expression parse(String str) {
        if (str == null || str.isBlank()) {
            throw new IllegalArgumentException("Входная строка не может быть пустой");
        }
        this.src = str.replaceAll("\\s+", "");
        this.pos = 0;
        Expression result = parseAddSub();
        if (pos < src.length()) {
            throw new IllegalArgumentException(
                    "Лишние символы в конце строки: " + src.substring(pos));
        }
        return result;
    }

    private Expression parseAddSub() {
        Expression left = parseMulDiv();
        while (pos < src.length()) {
            char op = src.charAt(pos);
            if (op == '+' || op == '-') {
                pos++;
                Expression right = parseMulDiv();
                left = (op == '+') ? new Add(left, right) : new Sub(left, right);
            } else {
                break;
            }
        }
        return left;
    }

    private Expression parseMulDiv() {
        Expression left = parsePrimary();
        while (pos < src.length()) {
            char op = src.charAt(pos);
            if (op == '*' || op == '/') {
                pos++;
                Expression right = parsePrimary();
                left = (op == '*') ? new Mul(left, right) : new Div(left, right);
            } else {
                break;
            }
        }
        return left;
    }

    private Expression parsePrimary() {
        if (pos >= src.length()) {
            throw new IllegalArgumentException("Неожиданный конец строки");
        }

        if (src.charAt(pos) == '(') {
            pos++;
            Expression inside = parseAddSub();
            if (pos >= src.length() || src.charAt(pos) != ')') {
                throw new IllegalArgumentException("Ожидалась закрывающая скобка ')'");
            }
            pos++;
            return inside;
        }

        int start = pos;
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (Character.isLetterOrDigit(c) || c == '.') {
                pos++;
            } else {
                break;
            }
        }

        if (start == pos) {
            throw new IllegalArgumentException(
                    "Ожидался идентификатор или число на позиции " + pos);
        }

        String token = src.substring(start, pos);
        try {
            return new Number(Double.parseDouble(token));
        } catch (NumberFormatException e) {
            return new Variable(token);
        }
    }
}