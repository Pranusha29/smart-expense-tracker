package com.expensetracker.controller;

import com.expensetracker.entity.Category;
import com.expensetracker.service.CategoryService;
import com.expensetracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService;

    public CategoryController(CategoryService categoryService, UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model, Authentication auth) {
        var user = getCurrentUser(auth);
        model.addAttribute("categories", categoryService.findAllByUser(user.getId()));
        return "categories/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult result,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        var user = getCurrentUser(auth);
        if (result.hasErrors()) {
            return "categories/form";
        }
        categoryService.save(category, user);
        redirectAttributes.addFlashAttribute("success", "Category created successfully.");
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Authentication auth) {
        var user = getCurrentUser(auth);
        var category = categoryService.findById(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        model.addAttribute("category", category);
        return "categories/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") Category category,
                         BindingResult result,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        var user = getCurrentUser(auth);
        if (result.hasErrors()) {
            return "categories/form";
        }
        category.setId(id);
        categoryService.save(category, user);
        redirectAttributes.addFlashAttribute("success", "Category updated successfully.");
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        var user = getCurrentUser(auth);
        categoryService.deleteById(id, user.getId());
        redirectAttributes.addFlashAttribute("success", "Category deleted.");
        return "redirect:/categories";
    }

    private com.expensetracker.entity.User getCurrentUser(Authentication auth) {
        var username = ((UserDetails) auth.getPrincipal()).getUsername();
        return userService.findByUsername(username).orElseThrow();
    }
}
