package com.manager.payments.adapter.out.persistence.receipts;

import com.manager.payments.adapter.in.rest.dto.models.FinancialReportDto;
import com.manager.payments.generator.FinancialReportGenerator;
import com.manager.payments.model.players.Category;
import com.manager.payments.model.receipts.ReceiptStatus;
import com.manager.payments.model.reports.FinancialReport;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class FinancialReportMapperTest {

    private final FinancialReportMapper mapper = new FinancialReportMapper();

    @Test
    void shouldMapFinancialReportToDto() {
        //given
        FinancialReport financialReport = FinancialReportGenerator.financialReport().build();
        FinancialReportDto expected = new FinancialReportDto(BigDecimal.valueOf(100), BigDecimal.valueOf(50),
                Map.of(ReceiptStatus.PAID, BigDecimal.valueOf(50), ReceiptStatus.PENDING, BigDecimal.valueOf(50)),
                Map.of(Category.SENIOR, Map.of(ReceiptStatus.PAID, BigDecimal.valueOf(50))),
                5.0, 2.0);

        //when
        FinancialReportDto financialReportDto = mapper.toFinancialReportDto(financialReport);

        //then
        assertThat(financialReportDto).isEqualTo(expected);
    }

    @Test
    void shouldCopySummaryMapsWhenMappingToDto() {
        //given
        FinancialReport financialReport = FinancialReportGenerator.financialReport().build();

        //when
        FinancialReportDto financialReportDto = mapper.toFinancialReportDto(financialReport);

        //then
        assertThat(financialReportDto.summaryByStatus()).isNotSameAs(financialReport.summaryByStatus());
        assertThat(financialReportDto.summaryByCategory()).isNotSameAs(financialReport.summaryByCategory());
    }

    @Test
    void shouldKeepSummaryMapsNullWhenTheyAreNull() {
        //given
        FinancialReport financialReport = FinancialReportGenerator.financialReport()
                .summaryByStatus(null)
                .summaryByCategory(null)
                .build();
        FinancialReportDto expected = new FinancialReportDto(BigDecimal.valueOf(100), BigDecimal.valueOf(50),
                null, null, 5.0, 2.0);

        //when
        FinancialReportDto financialReportDto = mapper.toFinancialReportDto(financialReport);

        //then
        assertThat(financialReportDto).isEqualTo(expected);
    }

    @Test
    void shouldReturnNullWhenFinancialReportIsNull() {
        //given - when - then
        assertThat(mapper.toFinancialReportDto(null)).isNull();
    }
}
