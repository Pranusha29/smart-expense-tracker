package com.expensetracker.service;

import com.expensetracker.entity.Expense;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class ReportExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public byte[] generateMonthlyReportPdf(LocalDate start, LocalDate end,
                                           BigDecimal totalSpending,
                                           List<Expense> expenses) throws DocumentException {
        var out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        document.add(new Paragraph("Monthly Expense Report", titleFont));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Period: " + start.format(DATE_FORMAT) + " - " + end.format(DATE_FORMAT), normalFont));
        document.add(new Paragraph("Total Spending: ₹" + String.format("%.2f", totalSpending), headerFont));
        document.add(new Paragraph(" "));

        if (expenses != null && !expenses.isEmpty()) {
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2, 2, 2, 2});
            table.addCell(createHeaderCell("Date", headerFont));
            table.addCell(createHeaderCell("Category", headerFont));
            table.addCell(createHeaderCell("Description", headerFont));
            table.addCell(createHeaderCell("Amount (₹)", headerFont));

            for (Expense e : expenses) {
                table.addCell(createCell(e.getExpenseDate().format(DATE_FORMAT), normalFont));
                table.addCell(createCell(e.getCategory().getName(), normalFont));
                table.addCell(createCell(e.getDescription(), normalFont));
                table.addCell(createCell(String.format("%.2f", e.getAmount()), normalFont));
            }
            document.add(table);
        } else {
            document.add(new Paragraph("No expenses in the selected period.", normalFont));
        }

        document.close();
        return out.toByteArray();
    }

    public byte[] generateCategoryReportPdf(LocalDate start, LocalDate end,
                                            Map<String, BigDecimal> spendingByCategory,
                                            BigDecimal totalSpending) throws DocumentException {
        var out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        document.add(new Paragraph("Category Expense Report", titleFont));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Period: " + start.format(DATE_FORMAT) + " - " + end.format(DATE_FORMAT), normalFont));
        document.add(new Paragraph("Total Spending: ₹" + String.format("%.2f", totalSpending), headerFont));
        document.add(new Paragraph(" "));

        if (spendingByCategory != null && !spendingByCategory.isEmpty()) {
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 2});
            table.addCell(createHeaderCell("Category", headerFont));
            table.addCell(createHeaderCell("Amount (₹)", headerFont));

            for (Map.Entry<String, BigDecimal> entry : spendingByCategory.entrySet()) {
                table.addCell(createCell(entry.getKey(), normalFont));
                table.addCell(createCell(String.format("%.2f", entry.getValue()), normalFont));
            }
            document.add(table);
        } else {
            document.add(new Paragraph("No expenses in the selected period.", normalFont));
        }

        document.close();
        return out.toByteArray();
    }

    public byte[] generateMonthlyReportExcel(LocalDate start, LocalDate end,
                                              BigDecimal totalSpending,
                                              List<Expense> expenses) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Monthly Report");
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);

            int rowNum = 0;
            org.apache.poi.ss.usermodel.Row titleRow = sheet.createRow(rowNum++);
            titleRow.createCell(0).setCellValue("Monthly Expense Report");
            rowNum++;

            org.apache.poi.ss.usermodel.Row periodRow = sheet.createRow(rowNum++);
            periodRow.createCell(0).setCellValue("Period: " + start.format(DATE_FORMAT) + " - " + end.format(DATE_FORMAT));
            org.apache.poi.ss.usermodel.Row totalRow = sheet.createRow(rowNum++);
            totalRow.createCell(0).setCellValue("Total Spending: ₹" + String.format("%.2f", totalSpending));
            rowNum++;

            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(rowNum++);
            String[] headers = {"Date", "Category", "Description", "Amount (₹)"};
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            if (expenses != null) {
                for (Expense e : expenses) {
                    org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(e.getExpenseDate().format(DATE_FORMAT));
                    row.createCell(1).setCellValue(e.getCategory().getName());
                    row.createCell(2).setCellValue(e.getDescription());
                    org.apache.poi.ss.usermodel.Cell amountCell = row.createCell(3);
                    amountCell.setCellValue(e.getAmount().doubleValue());
                    amountCell.setCellStyle(currencyStyle);
                }
            }

            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            var out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel", e);
        }
    }

    public byte[] generateCategoryReportExcel(LocalDate start, LocalDate end,
                                               Map<String, BigDecimal> spendingByCategory,
                                               BigDecimal totalSpending) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Category Report");
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);

            int rowNum = 0;
            org.apache.poi.ss.usermodel.Row titleRow = sheet.createRow(rowNum++);
            titleRow.createCell(0).setCellValue("Category Expense Report");
            rowNum++;

            org.apache.poi.ss.usermodel.Row periodRow = sheet.createRow(rowNum++);
            periodRow.createCell(0).setCellValue("Period: " + start.format(DATE_FORMAT) + " - " + end.format(DATE_FORMAT));
            org.apache.poi.ss.usermodel.Row totalRow = sheet.createRow(rowNum++);
            totalRow.createCell(0).setCellValue("Total Spending: ₹" + String.format("%.2f", totalSpending));
            rowNum++;

            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(rowNum++);
            headerRow.createCell(0).setCellValue("Category");
            headerRow.getCell(0).setCellStyle(headerStyle);
            headerRow.createCell(1).setCellValue("Amount (₹)");
            headerRow.getCell(1).setCellStyle(headerStyle);

            if (spendingByCategory != null) {
                for (Map.Entry<String, BigDecimal> entry : spendingByCategory.entrySet()) {
                    org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(entry.getKey());
                    org.apache.poi.ss.usermodel.Cell amountCell = row.createCell(1);
                    amountCell.setCellValue(entry.getValue().doubleValue());
                    amountCell.setCellStyle(currencyStyle);
                }
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            var out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel", e);
        }
    }

    private com.lowagie.text.pdf.PdfPCell createHeaderCell(String text, Font font) {
        var cell = new com.lowagie.text.pdf.PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new java.awt.Color(0x93, 0x78, 0xB5));
        cell.setPadding(5);
        return cell;
    }

    private com.lowagie.text.pdf.PdfPCell createCell(String text, Font font) {
        return new com.lowagie.text.pdf.PdfPCell(new Phrase(text, font));
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LAVENDER.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
        return style;
    }
}
