package com.expensetracker.service;

import com.expensetracker.entity.Category;
import com.expensetracker.entity.User;
import com.expensetracker.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAllByUser(Long userId) {
        return categoryRepository.findByUserIdOrderByNameAsc(userId);
    }

    public Optional<Category> findById(Long id, Long userId) {
        return categoryRepository.findById(id)
                .filter(c -> c.getUser().getId().equals(userId));
    }

    @Transactional
    public Category save(Category category, User user) {
        category.setUser(user);
        if (category.getId() != null) {
            // Update existing category: load from DB and update only editable fields.
            // Do NOT save the form-bound category directly, as it has an empty expenses list,
            // which would trigger orphanRemoval and delete all expenses for this category.
            var existing = categoryRepository.findById(category.getId())
                    .filter(c -> c.getUser().getId().equals(user.getId()))
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            existing.setName(category.getName());
            existing.setDescription(category.getDescription());
            existing.setIcon(category.getIcon());
            existing.setBudgetLimit(category.getBudgetLimit());
            existing.setUser(user);
            return categoryRepository.save(existing);
        }
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteById(Long id, Long userId) {
        findById(id, userId).ifPresent(categoryRepository::delete);
    }
}
