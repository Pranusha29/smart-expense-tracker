package com.expensetracker.service;

import com.expensetracker.dto.BudgetAlert;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;

    public ReportService(ExpenseRepository expenseRepository, CategoryRepository categoryRepository) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
    }

    public BigDecimal getTotalSpending(Long userId, LocalDate start, LocalDate end) {
        var sum = expenseRepository.sumAmountByUserIdAndDateRange(userId, start, end);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    public BigDecimal getMonthlyTotal(Long userId, YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        return getTotalSpending(userId, start, end);
    }

    public Map<String, BigDecimal> getSpendingByCategory(Long userId, LocalDate start, LocalDate end) {
        var results = expenseRepository.sumByCategoryForUserAndDateRange(userId, start, end);
        var spendingByCategory = new HashMap<String, BigDecimal>();
        for (Object[] row : results) {
            Long categoryId = (Long) row[0];
            BigDecimal total = (BigDecimal) row[1];
            categoryRepository.findById(categoryId)
                    .ifPresent(c -> spendingByCategory.put(c.getName(), total));
        }
        return spendingByCategory;
    }

    public List<Expense> getExpensesInRange(Long userId, LocalDate start, LocalDate end) {
        return expenseRepository.findByUserIdAndExpenseDateBetween(userId, start, end);
    }

    public List<BudgetAlert> getBudgetAlerts(Long userId, YearMonth month) {
        List<Category> categories = categoryRepository.findByUserIdOrderByNameAsc(userId);
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        var results = expenseRepository.sumByCategoryForUserAndDateRange(userId, start, end);
        Map<Long, BigDecimal> spendingByCategoryId = new HashMap<>();
        for (Object[] row : results) {
            spendingByCategoryId.put((Long) row[0], (BigDecimal) row[1]);
        }
        List<BudgetAlert> alerts = new ArrayList<>();
        for (Category cat : categories) {
            if (cat.getBudgetLimit() != null && cat.getBudgetLimit().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal spent = spendingByCategoryId.getOrDefault(cat.getId(), BigDecimal.ZERO);
                if (spent.compareTo(cat.getBudgetLimit()) >= 0) {
                    alerts.add(new BudgetAlert(cat.getName(), cat.getBudgetLimit(), spent, "exceeded"));
                } else if (spent.compareTo(cat.getBudgetLimit().multiply(new BigDecimal("0.9"))) >= 0) {
                    alerts.add(new BudgetAlert(cat.getName(), cat.getBudgetLimit(), spent, "approaching"));
                }
            }
        }
        return alerts;
    }
}
