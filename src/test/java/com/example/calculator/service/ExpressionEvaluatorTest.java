package com.example.calculator.service;

import com.example.calculator.exception.InvalidExpressionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpressionEvaluatorTest {

    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();

    private String eval(String expr) {
        BigDecimal v = evaluator.evaluate(expr).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros();
        return v.compareTo(BigDecimal.ZERO) == 0 ? "0" : v.toPlainString();
    }

    @Test
    void basicOperations() {
        assertEquals("5", eval("2+3"));
        assertEquals("-1", eval("2-3"));
        assertEquals("6", eval("2*3"));
        assertEquals("2.5", eval("5/2"));
    }

    @Test
    void operatorPrecedence() {
        assertEquals("14", eval("2+3*4"));
        assertEquals("20", eval("(2+3)*4"));
        assertEquals("512", eval("2^3^2"));
    }

    @Test
    void decimalsAreExact() {
        assertEquals("0.3", eval("0.1+0.2"));
        assertEquals("0.3333333333", eval("1/3"));
    }

    @Test
    void unaryMinusAndPercent() {
        assertEquals("-8", eval("-(3+5)"));
        assertEquals("5", eval("--5"));
        assertEquals("25", eval("50%*50"));
    }

    @Test
    void squareRoot() {
        assertEquals("12", eval("sqrt(144)"));
        assertEquals("1.4142135624", eval("sqrt(2)"));
    }

    @Test
    void invalidInputIsRejected() {
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("5/0"));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("2+"));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("(2+3"));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("1.2.3"));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("sqrt(-4)"));
        assertThrows(InvalidExpressionException.class, () -> evaluator.evaluate("abc"));
    }
}