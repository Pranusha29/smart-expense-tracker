package com.expensetracker.controller;

import com.expensetracker.entity.Expense;
import com.expensetracker.service.CategoryService;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final com.expensetracker.service.ReportService reportService;

    public ExpenseController(ExpenseService expenseService,
                             CategoryService categoryService,
                             UserService userService,
                             com.expensetracker.service.ReportService reportService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.reportService = reportService;
    }

    @GetMapping
    public String list(Model model,
                       Authentication auth,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) Long categoryId) {
        var user = getCurrentUser(auth);
        var pageable = PageRequest.of(page, 10, Sort.by("expenseDate").descending());
        Page<Expense> expenses = categoryId != null
                ? expenseService.findByUserIdAndCategory(user.getId(), categoryId, pageable)
                : expenseService.findAllByUser(user.getId(), pageable);
        var categories = categoryService.findAllByUser(user.getId());
        var selectedCategory = categoryId != null
                ? categories.stream().filter(c -> c.getId().equals(categoryId)).findFirst().orElse(null)
                : null;
        model.addAttribute("expenses", expenses);
        model.addAttribute("categories", categories);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedCategory", selectedCategory);
        return "expenses/list";
    }

    @GetMapping("/new")
    public String createForm(Model model, Authentication auth) {
        var user = getCurrentUser(auth);
        var expense = new Expense();
        expense.setExpenseDate(java.time.LocalDate.now());
        expense.setCategory(new com.expensetracker.entity.Category()); // For form binding
        model.addAttribute("expense", expense);
        model.addAttribute("categories", categoryService.findAllByUser(user.getId()));
        return "expenses/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("expense") Expense expense,
                         BindingResult result,
                         Authentication auth,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        var user = getCurrentUser(auth);
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllByUser(user.getId()));
            return "expenses/form";
        }
        var saved = expenseService.save(expense, user);
        redirectAttributes.addFlashAttribute("success", "Expense added successfully.");
        var alerts = reportService.getBudgetAlerts(user.getId(), java.time.YearMonth.now());
        var categoryAlert = alerts.stream()
                .filter(a -> a.getCategoryName().equals(saved.getCategory().getName()))
                .findFirst();
        if (categoryAlert.isPresent()) {
            var a = categoryAlert.get();
            if ("exceeded".equals(a.getType())) {
                redirectAttributes.addFlashAttribute("budgetWarning", "Budget exceeded for " + a.getCategoryName() + "! Spent ₹" + String.format("%.2f", a.getSpent()) + " (budget: ₹" + String.format("%.2f", a.getBudgetLimit()) + ")");
            } else {
                redirectAttributes.addFlashAttribute("budgetWarning", "Approaching budget limit for " + a.getCategoryName() + ".");
            }
        }
        return "redirect:/expenses";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Authentication auth) {
        var user = getCurrentUser(auth);
        var expense = expenseService.findById(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        model.addAttribute("expense", expense);
        model.addAttribute("categories", categoryService.findAllByUser(user.getId()));
        return "expenses/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("expense") Expense expense,
                         BindingResult result,
                         Authentication auth,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        var user = getCurrentUser(auth);
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllByUser(user.getId()));
            return "expenses/form";
        }
        expense.setId(id);
        var saved = expenseService.save(expense, user);
        redirectAttributes.addFlashAttribute("success", "Expense updated successfully.");
        var alerts = reportService.getBudgetAlerts(user.getId(), java.time.YearMonth.now());
        var categoryAlert = alerts.stream()
                .filter(a -> a.getCategoryName().equals(saved.getCategory().getName()))
                .findFirst();
        if (categoryAlert.isPresent()) {
            var a = categoryAlert.get();
            if ("exceeded".equals(a.getType())) {
                redirectAttributes.addFlashAttribute("budgetWarning", "Budget exceeded for " + a.getCategoryName() + "! Spent ₹" + String.format("%.2f", a.getSpent()) + " (budget: ₹" + String.format("%.2f", a.getBudgetLimit()) + ")");
            } else {
                redirectAttributes.addFlashAttribute("budgetWarning", "Approaching budget limit for " + a.getCategoryName() + ".");
            }
        }
        return "redirect:/expenses";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        var user = getCurrentUser(auth);
        expenseService.deleteById(id, user.getId());
        redirectAttributes.addFlashAttribute("success", "Expense deleted.");
        return "redirect:/expenses";
    }

    private com.expensetracker.entity.User getCurrentUser(Authentication auth) {
        var username = ((UserDetails) auth.getPrincipal()).getUsername();
        return userService.findByUsername(username).orElseThrow();
    }
}
