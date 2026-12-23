package com.manager.payments.model.exceptions;

import com.manager.shared.ErrorCode;
import com.manager.shared.exception.GenericException;

import java.util.UUID;

public class SubscriptionNotFoundException extends GenericException {
    public SubscriptionNotFoundException(UUID playerId, UUID paymentId) {
        super("No active subscription exists between player " + playerId + " and payment " + paymentId,
                ErrorCode.NOT_FOUND);
    }
}
