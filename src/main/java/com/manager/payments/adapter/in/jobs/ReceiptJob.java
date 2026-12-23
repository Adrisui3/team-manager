package com.manager.payments.adapter.in.jobs;

import com.manager.payments.application.port.in.receipts.ProcessOverdueReceiptsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class ReceiptJob {

    private final ProcessOverdueReceiptsUseCase processOverdueReceiptsUseCase;
    private final Clock clock;

    @Scheduled(cron = "${scheduled-jobs.receipts.cron}", zone = "${app.time-zone}")
    public void updateOverdueReceipts() {
        LocalDate now = LocalDate.now(clock);
        processOverdueReceiptsUseCase.processOverdueReceipts(now);
    }
}
