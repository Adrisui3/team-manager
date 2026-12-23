package com.manager.payments.model.exceptions;

import com.manager.shared.ErrorCode;
import com.manager.shared.exception.GenericException;

import java.util.UUID;

public class SubscriptionAlreadyExistsException extends GenericException {
    public SubscriptionAlreadyExistsException(UUID playerId, UUID paymentId) {
        super("An active subscription already exists between player " + playerId + " and payment " + paymentId,
                ErrorCode.ALREADY_EXISTS);
    }
}
