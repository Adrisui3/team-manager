package com.manager.payments.adapter.in.jobs;

import com.manager.payments.application.port.in.payments.ProcessExpiredPaymentsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class PaymentJob {

    private final ProcessExpiredPaymentsUseCase processExpiredPaymentsUseCase;
    private final Clock clock;

    @Scheduled(cron = "${scheduled-jobs.payments.cron}", zone = "${app.time-zone}")
    public void updateExpiredPayments() {
        LocalDate now = LocalDate.now(clock);
        processExpiredPaymentsUseCase.processExpiredPayments(now);
    }
}
