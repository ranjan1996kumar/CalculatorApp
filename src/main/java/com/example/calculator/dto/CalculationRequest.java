package com.example.calculator.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class CalculationRequest {

    @NotBlank(message = "Expression is required")
    @Size(max = 200, message = "Expression is too long")
    private String expression;

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }
}

