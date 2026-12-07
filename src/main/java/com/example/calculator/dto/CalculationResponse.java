package com.example.calculator.dto;

import java.time.LocalDateTime;

public class CalculationResponse {

    private String expression;
    private String result;
    private LocalDateTime calculatedAt;

    public CalculationResponse() {
    }

    public CalculationResponse(String expression, String result, LocalDateTime calculatedAt) {
        this.expression = expression;
        this.result = result;
        this.calculatedAt = calculatedAt;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

}