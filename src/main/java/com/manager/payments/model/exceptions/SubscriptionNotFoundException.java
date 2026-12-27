package com.manager.payments.model.exceptions;

import com.manager.shared.ErrorCode;
import com.manager.shared.exception.GenericException;

import java.util.UUID;

public class SubscriptionNotFoundException extends GenericException {
    private SubscriptionNotFoundException(String msg) {
        super(msg, ErrorCode.NOT_FOUND);
    }

    public static SubscriptionNotFoundException byPlayerAndPayment(UUID playerId, UUID paymentId){
        return new SubscriptionNotFoundException("No active subscription exists between player " + playerId + " and payment " + paymentId);
    }

    public static SubscriptionNotFoundException byId(UUID id){
        return new SubscriptionNotFoundException("No subscription found with id " + id);
    }
}
