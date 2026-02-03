package com.banking.ledger.domain.exceptions;


import com.banking.ledger.domain.validation.handler.NotificationValidationHandler;

public class NotificationException extends DomainException {
    public NotificationException(final String message, final NotificationValidationHandler notificationHandler) {
        super(message, notificationHandler.getErrors());
    }
}
