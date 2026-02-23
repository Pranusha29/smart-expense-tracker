package com.expensetracker.dto;

import java.math.BigDecimal;

public class BudgetAlert {

    private final String categoryName;
    private final BigDecimal budgetLimit;
    private final BigDecimal spent;
    private final String type; // "exceeded" or "approaching"

    public BudgetAlert(String categoryName, BigDecimal budgetLimit, BigDecimal spent, String type) {
        this.categoryName = categoryName;
        this.budgetLimit = budgetLimit;
        this.spent = spent;
        this.type = type;
    }

    public String getCategoryName() { return categoryName; }
    public BigDecimal getBudgetLimit() { return budgetLimit; }
    public BigDecimal getSpent() { return spent; }
    public String getType() { return type; }
}
