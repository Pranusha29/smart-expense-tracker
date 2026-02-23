package com.expensetracker.dto;

import java.math.BigDecimal;

public record ChartEntry(String categoryName, BigDecimal amount, BigDecimal percent) {}
