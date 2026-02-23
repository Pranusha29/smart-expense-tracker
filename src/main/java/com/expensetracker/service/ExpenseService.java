package com.expensetracker.service;

import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.repository.ExpenseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryService categoryService;

    public ExpenseService(ExpenseRepository expenseRepository, CategoryService categoryService) {
        this.expenseRepository = expenseRepository;
        this.categoryService = categoryService;
    }

    public Page<Expense> findAllByUser(Long userId, Pageable pageable) {
        return expenseRepository.findByUserIdOrderByExpenseDateDesc(userId, pageable);
    }

    public List<Expense> findAllByUser(Long userId) {
        return expenseRepository.findByUserIdOrderByExpenseDateDesc(userId);
    }

    public Page<Expense> findByUserIdAndCategory(Long userId, Long categoryId, Pageable pageable) {
        return expenseRepository.findByUserIdAndCategoryIdOrderByExpenseDateDesc(userId, categoryId, pageable);
    }

    public Optional<Expense> findById(Long id, Long userId) {
        return expenseRepository.findById(id)
                .filter(e -> e.getUser().getId().equals(userId));
    }

    @Transactional
    public Expense save(Expense expense, User user) {
        var category = categoryService.findById(expense.getCategory().getId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        expense.setCategory(category);
        expense.setUser(user);
        return expenseRepository.save(expense);
    }

    @Transactional
    public void deleteById(Long id, Long userId) {
        findById(id, userId).ifPresent(expenseRepository::delete);
    }
}
