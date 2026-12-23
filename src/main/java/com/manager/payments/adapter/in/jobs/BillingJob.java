package com.manager.payments.adapter.in.jobs;

import com.manager.payments.application.port.in.receipts.IssueNewReceiptsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class BillingJob {

    private final IssueNewReceiptsUseCase issueNewReceiptsUseCase;
    private final Clock clock;

    @Scheduled(cron = "${scheduled-jobs.billing.cron}", zone = "${app.time-zone}")
    public void billing() {
        LocalDate now = LocalDate.now(clock);
        issueNewReceiptsUseCase.issueNewReceipts(now);
    }
}
