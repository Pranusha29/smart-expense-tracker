package com.expensetracker.controller;

import com.expensetracker.entity.Expense;
import com.expensetracker.service.ReportExportService;
import com.expensetracker.service.ReportService;
import com.expensetracker.service.UserService;
import com.lowagie.text.DocumentException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.expensetracker.dto.ChartEntry;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final ReportExportService reportExportService;
    private final UserService userService;

    public ReportController(ReportService reportService, ReportExportService reportExportService, UserService userService) {
        this.reportService = reportService;
        this.reportExportService = reportExportService;
        this.userService = userService;
    }

    @GetMapping
    public String reports(
            Model model,
            Authentication auth,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        var user = getCurrentUser(auth);
        var now = LocalDate.now();
        if (start == null) start = now.withDayOfMonth(1);
        if (end == null) end = now;

        var total = reportService.getTotalSpending(user.getId(), start, end);
        var byCategory = reportService.getSpendingByCategory(user.getId(), start, end);

        var sorted = new ArrayList<>(byCategory.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        var chartEntries = new ArrayList<ChartEntry>();
        for (var e : sorted) {
            var pct = total.compareTo(BigDecimal.ZERO) > 0
                    ? e.getValue().divide(total, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            chartEntries.add(new ChartEntry(e.getKey(), e.getValue(), pct));
        }

        model.addAttribute("start", start);
        model.addAttribute("end", end);
        model.addAttribute("totalSpending", total);
        model.addAttribute("spendingByCategory", byCategory);
        model.addAttribute("chartEntries", chartEntries);
        return "reports/index";
    }

    @GetMapping("/export/monthly")
    public ResponseEntity<byte[]> exportMonthlyReport(
            Authentication auth,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(defaultValue = "pdf") String format
    ) throws DocumentException {
        var user = getCurrentUser(auth);
        var now = LocalDate.now();
        if (start == null) start = now.withDayOfMonth(1);
        if (end == null) end = now;

        var total = reportService.getTotalSpending(user.getId(), start, end);
        List<Expense> expenses = reportService.getExpensesInRange(user.getId(), start, end);

        byte[] bytes;
        String filename;
        MediaType contentType;

        if ("excel".equalsIgnoreCase(format) || "xlsx".equalsIgnoreCase(format)) {
            bytes = reportExportService.generateMonthlyReportExcel(start, end, total, expenses);
            filename = "monthly-expense-report-" + start.format(DateTimeFormatter.ISO_LOCAL_DATE) + "-to-" + end.format(DateTimeFormatter.ISO_LOCAL_DATE) + ".xlsx";
            contentType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        } else {
            bytes = reportExportService.generateMonthlyReportPdf(start, end, total, expenses);
            filename = "monthly-expense-report-" + start.format(DateTimeFormatter.ISO_LOCAL_DATE) + "-to-" + end.format(DateTimeFormatter.ISO_LOCAL_DATE) + ".pdf";
            contentType = MediaType.APPLICATION_PDF;
        }

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(bytes);
    }

    @GetMapping("/export/category")
    public ResponseEntity<byte[]> exportCategoryReport(
            Authentication auth,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(defaultValue = "pdf") String format
    ) throws DocumentException {
        var user = getCurrentUser(auth);
        var now = LocalDate.now();
        if (start == null) start = now.withDayOfMonth(1);
        if (end == null) end = now;

        var total = reportService.getTotalSpending(user.getId(), start, end);
        var byCategory = reportService.getSpendingByCategory(user.getId(), start, end);

        byte[] bytes;
        String filename;
        MediaType contentType;

        if ("excel".equalsIgnoreCase(format) || "xlsx".equalsIgnoreCase(format)) {
            bytes = reportExportService.generateCategoryReportExcel(start, end, byCategory, total);
            filename = "category-report-" + start.format(DateTimeFormatter.ISO_LOCAL_DATE) + "-to-" + end.format(DateTimeFormatter.ISO_LOCAL_DATE) + ".xlsx";
            contentType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        } else {
            bytes = reportExportService.generateCategoryReportPdf(start, end, byCategory, total);
            filename = "category-report-" + start.format(DateTimeFormatter.ISO_LOCAL_DATE) + "-to-" + end.format(DateTimeFormatter.ISO_LOCAL_DATE) + ".pdf";
            contentType = MediaType.APPLICATION_PDF;
        }

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(bytes);
    }

    private com.expensetracker.entity.User getCurrentUser(Authentication auth) {
        var username = ((UserDetails) auth.getPrincipal()).getUsername();
        return userService.findByUsername(username).orElseThrow();
    }
}
