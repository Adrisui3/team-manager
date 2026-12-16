package com.manager.payments.model.exceptions;

import com.manager.shared.ErrorCode;
import com.manager.shared.exception.GenericException;

import java.time.LocalDate;

public class InvalidSubscriptionEndDateException extends GenericException {
    private InvalidSubscriptionEndDateException(String message) {
        super(message, ErrorCode.INVALID);
    }

    public static InvalidSubscriptionEndDateException beforeStartDate(LocalDate endDate, LocalDate startDate) {
        return new InvalidSubscriptionEndDateException("Subscription end date " + endDate + " cannot be before its " +
                "start date " + startDate);
    }

    public static InvalidSubscriptionEndDateException afterPaymentEndDate(LocalDate endDate, LocalDate paymentEndDate) {
        return new InvalidSubscriptionEndDateException("Subscription end date " + endDate + " cannot be after the " +
                "payment end date " + paymentEndDate);
    }
}
