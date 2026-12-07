package com.example.calculator.service;

import com.example.calculator.exception.InvalidExpressionException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Small recursive-descent parser. Supports + - * / ^, brackets,
 * unary minus, postfix % (percent) and sqrt(...).
 *
 * expr    -> term (('+' | '-') term)*
 * term    -> power (('*' | '/') power)*
 * power   -> unary ('^' power)?
 * unary   -> ('-' | '+') unary | postfix
 * postfix -> primary '%'*
 * primary -> number | '(' expr ')' | 'sqrt' '(' expr ')'
 */
@Component
public class ExpressionEvaluator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public BigDecimal evaluate(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new InvalidExpressionException("Expression is empty");
        }
        Parser parser = new Parser(expression.replaceAll("\\s+", ""));
        BigDecimal result = parser.parseExpression();
        if (parser.pos < parser.input.length()) {
            throw new InvalidExpressionException("Unexpected '" + parser.input.charAt(parser.pos) + "'");
        }
        return result;
    }

    private static class Parser {
        private final String input;
        private int pos = 0;

        Parser(String input) {
            this.input = input;
        }

        BigDecimal parseExpression() {
            BigDecimal value = parseTerm();
            while (pos < input.length()) {
                char op = input.charAt(pos);
                if (op == '+') {
                    pos++;
                    value = value.add(parseTerm(), MC);
                } else if (op == '-') {
                    pos++;
                    value = value.subtract(parseTerm(), MC);
                } else {
                    break;
                }
            }
            return value;
        }

        BigDecimal parseTerm() {
            BigDecimal value = parsePower();
            while (pos < input.length()) {
                char op = input.charAt(pos);
                if (op == '*') {
                    pos++;
                    value = value.multiply(parsePower(), MC);
                } else if (op == '/') {
                    pos++;
                    BigDecimal divisor = parsePower();
                    if (divisor.compareTo(BigDecimal.ZERO) == 0) {
                        throw new InvalidExpressionException("Cannot divide by zero");
                    }
                    value = value.divide(divisor, MC);
                } else {
                    break;
                }
            }
            return value;
        }

        BigDecimal parsePower() {
            BigDecimal base = parseUnary();
            if (pos < input.length() && input.charAt(pos) == '^') {
                pos++;
                BigDecimal exponent = parsePower();
                return power(base, exponent);
            }
            return base;
        }

        BigDecimal parseUnary() {
            if (pos < input.length()) {
                char c = input.charAt(pos);
                if (c == '-') {
                    pos++;
                    return parseUnary().negate();
                }
                if (c == '+') {
                    pos++;
                    return parseUnary();
                }
            }
            return parsePostfix();
        }

        BigDecimal parsePostfix() {
            BigDecimal value = parsePrimary();
            while (pos < input.length() && input.charAt(pos) == '%') {
                pos++;
                value = value.divide(HUNDRED, MC);
            }
            return value;
        }

        BigDecimal parsePrimary() {
            if (pos >= input.length()) {
                throw new InvalidExpressionException("Expression ends unexpectedly");
            }

            char c = input.charAt(pos);

            if (c == '(') {
                pos++;
                BigDecimal value = parseExpression();
                expect(')');
                return value;
            }

            if (input.startsWith("sqrt", pos)) {
                pos += 4;
                expect('(');
                BigDecimal value = parseExpression();
                expect(')');
                if (value.signum() < 0) {
                    throw new InvalidExpressionException("Square root of a negative number");
                }
                return sqrt(value);
            }

            if (Character.isDigit(c) || c == '.') {
                return parseNumber();
            }

            throw new InvalidExpressionException("Unexpected '" + c + "'");
        }

        BigDecimal parseNumber() {
            int start = pos;
            boolean dotSeen = false;
            while (pos < input.length()) {
                char c = input.charAt(pos);
                if (c == '.') {
                    if (dotSeen) {
                        throw new InvalidExpressionException("Number has more than one decimal point");
                    }
                    dotSeen = true;
                } else if (!Character.isDigit(c)) {
                    break;
                }
                pos++;
            }
            String number = input.substring(start, pos);
            if (".".equals(number)) {
                throw new InvalidExpressionException("Invalid number");
            }
            return new BigDecimal(number);
        }

        void expect(char expected) {
            if (pos >= input.length() || input.charAt(pos) != expected) {
                throw new InvalidExpressionException("Missing '" + expected + "'");
            }
            pos++;
        }

        BigDecimal power(BigDecimal base, BigDecimal exponent) {
            // Whole-number exponents stay exact; anything else falls back to double.
            if (exponent.signum() == 0 || exponent.stripTrailingZeros().scale() <= 0) {
                int n;
                try {
                    n = exponent.intValueExact();
                } catch (ArithmeticException e) {
                    throw new InvalidExpressionException("Exponent is too large");
                }
                if (Math.abs(n) > 999) {
                    throw new InvalidExpressionException("Exponent is too large");
                }
                if (n < 0 && base.signum() == 0) {
                    throw new InvalidExpressionException("Cannot divide by zero");
                }
                return base.pow(n, MC);
            }
            double result = Math.pow(base.doubleValue(), exponent.doubleValue());
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new InvalidExpressionException("Result is not a real number");
            }
            return new BigDecimal(result, MC);
        }

        BigDecimal sqrt(BigDecimal value) {
            if (value.signum() == 0) {
                return BigDecimal.ZERO;
            }
            // Newton's method, since BigDecimal.sqrt only exists from Java 9
            BigDecimal x = new BigDecimal(Math.sqrt(value.doubleValue()), MC);
            BigDecimal two = new BigDecimal("2");
            for (int i = 0; i < 10; i++) {
                x = x.add(value.divide(x, MC), MC).divide(two, MC);
            }
            return x;
        }
    }
}