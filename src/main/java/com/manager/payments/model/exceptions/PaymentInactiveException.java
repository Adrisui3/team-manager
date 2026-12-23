package com.manager.payments.model.exceptions;

import com.manager.shared.ErrorCode;
import com.manager.shared.exception.GenericException;

public class PaymentInactiveException extends GenericException {
    public PaymentInactiveException() {
        super("Cannot perform action on inactive payment", ErrorCode.DISABLED);
    }
}
