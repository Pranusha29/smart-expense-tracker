package com.expensetracker.controller;

import com.expensetracker.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.expensetracker.dto.ChartEntry;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final ReportService reportService;
    private final com.expensetracker.service.UserService userService;

    public DashboardController(ReportService reportService,
                               com.expensetracker.service.UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth, RedirectAttributes redirectAttributes,
                            HttpServletRequest request, HttpServletResponse response) {
        var userDetails = (UserDetails) auth.getPrincipal();
        var user = userService.findByUsername(userDetails.getUsername())
                .orElse(null);
        if (user == null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
            redirectAttributes.addFlashAttribute("success", "Session expired. Please login again.");
            return "redirect:/login";
        }

        var thisMonth = YearMonth.now();
        var totalThisMonth = reportService.getMonthlyTotal(user.getId(), thisMonth);
        var start = thisMonth.atDay(1);
        var end = thisMonth.atEndOfMonth();
        Map<String, java.math.BigDecimal> byCategory = reportService.getSpendingByCategory(user.getId(), start, end);
        var budgetAlerts = reportService.getBudgetAlerts(user.getId(), thisMonth);

        var sorted = new ArrayList<>(byCategory.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        var chartEntries = new ArrayList<ChartEntry>();
        for (var e : sorted) {
            var pct = totalThisMonth.compareTo(BigDecimal.ZERO) > 0
                    ? e.getValue().divide(totalThisMonth, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            chartEntries.add(new ChartEntry(e.getKey(), e.getValue(), pct));
        }

        model.addAttribute("totalThisMonth", totalThisMonth);
        model.addAttribute("spendingByCategory", byCategory);
        model.addAttribute("chartEntries", chartEntries);
        model.addAttribute("month", thisMonth);
        model.addAttribute("budgetAlerts", budgetAlerts);
        return "dashboard";
    }
}
