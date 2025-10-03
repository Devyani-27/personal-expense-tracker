// src/main/java/com/example/expensetracker/dto/BudgetUpdate.java
package com.example.expensetracker.dto;

public class BudgetUpdate {
    private double usage;
    private double forecast;

    public BudgetUpdate(double usage, double forecast) {
        this.usage = usage;
        this.forecast = forecast;
    }

    public double getUsage() {
        return usage;
    }

    public double getForecast() {
        return forecast;
    }
}
