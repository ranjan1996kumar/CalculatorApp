package com.example.calculator.service;

import com.example.calculator.dto.CalculationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Service
public class CalculatorService {

    private final ExpressionEvaluator evaluator;
    private final LinkedList<CalculationResponse> history = new LinkedList<>();

    @Value("${app.history.max-size:20}")
    private int maxHistory;

    public CalculatorService(ExpressionEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    public CalculationResponse calculate(String expression) {
        BigDecimal value = evaluator.evaluate(expression);
        CalculationResponse response = new CalculationResponse(
                expression.trim(), format(value), LocalDateTime.now());

        synchronized (history) {
            history.addFirst(response);
            while (history.size() > maxHistory) {
                history.removeLast();
            }
        }
        return response;
    }

    public List<CalculationResponse> getHistory() {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    public void clearHistory() {
        synchronized (history) {
            history.clear();
        }
    }

    // Keep up to 10 decimal places and drop trailing zeros, so 0.1+0.2 shows 0.3
    private String format(BigDecimal value) {
        BigDecimal rounded = value.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros();
        if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return rounded.toPlainString();
    }
}