package com.manager.payments.adapter.out.persistence.receipts;

import com.manager.payments.adapter.in.rest.dto.models.FinancialReportDto;
import com.manager.payments.model.reports.FinancialReport;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;

@Component
public class FinancialReportMapper {

    public FinancialReportDto toFinancialReportDto(FinancialReport financialReport) {
        if (financialReport == null) {
            return null;
        }

        return new FinancialReportDto(
                financialReport.totalAmount(),
                financialReport.paidAmount(),
                financialReport.summaryByStatus() != null
                        ? new LinkedHashMap<>(financialReport.summaryByStatus()) : null,
                financialReport.summaryByCategory() != null
                        ? new LinkedHashMap<>(financialReport.summaryByCategory()) : null,
                financialReport.averageDaysToPay(),
                financialReport.averageDaysDelay()
        );
    }
}
