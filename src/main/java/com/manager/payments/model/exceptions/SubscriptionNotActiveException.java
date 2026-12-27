package com.manager.payments.model.exceptions;

import com.manager.payments.model.subscriptions.SubscriptionStatus;
import com.manager.shared.ErrorCode;
import com.manager.shared.exception.GenericException;

import java.util.UUID;

public class SubscriptionNotActiveException extends GenericException {
    public SubscriptionNotActiveException(UUID subscriptionId, SubscriptionStatus status) {
        super("Subscription with id " + subscriptionId + " cannot be cancelled because its status is " + status,
                ErrorCode.CONFLICT);
    }
}
