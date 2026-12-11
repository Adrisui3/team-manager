package com.manager.payments.generator;

import com.manager.payments.model.players.Category;
import com.manager.payments.model.receipts.ReceiptStatus;
import com.manager.payments.model.reports.FinancialReport;

import java.math.BigDecimal;
import java.util.Map;

public final class FinancialReportGenerator {

    private final FinancialReport.FinancialReportBuilder builder;

    private FinancialReportGenerator() {
        this.builder = FinancialReport.builder();
    }

    public static FinancialReportGenerator financialReport() {
        FinancialReportGenerator generator = new FinancialReportGenerator();
        generator.totalAmount(BigDecimal.valueOf(100));
        generator.paidAmount(BigDecimal.valueOf(50));
        generator.summaryByStatus(Map.of(ReceiptStatus.PAID, BigDecimal.valueOf(50), ReceiptStatus.PENDING, BigDecimal.valueOf(50)));
        generator.summaryByCategory(Map.of(Category.SENIOR, Map.of(ReceiptStatus.PAID, BigDecimal.valueOf(50))));
        generator.averageDaysToPay(5.0);
        generator.averageDaysDelay(2.0);
        return generator;
    }

    public FinancialReportGenerator totalAmount(BigDecimal totalAmount) {
        builder.totalAmount(totalAmount);
        return this;
    }

    public FinancialReportGenerator paidAmount(BigDecimal paidAmount) {
        builder.paidAmount(paidAmount);
        return this;
    }

    public FinancialReportGenerator summaryByStatus(Map<ReceiptStatus, BigDecimal> summaryByStatus) {
        builder.summaryByStatus(summaryByStatus);
        return this;
    }

    public FinancialReportGenerator summaryByCategory(Map<Category, Map<ReceiptStatus, BigDecimal>> summaryByCategory) {
        builder.summaryByCategory(summaryByCategory);
        return this;
    }

    public FinancialReportGenerator averageDaysToPay(double averageDaysToPay) {
        builder.averageDaysToPay(averageDaysToPay);
        return this;
    }

    public FinancialReportGenerator averageDaysDelay(double averageDaysDelay) {
        builder.averageDaysDelay(averageDaysDelay);
        return this;
    }

    public FinancialReport build() {
        return builder.build();
    }
}
