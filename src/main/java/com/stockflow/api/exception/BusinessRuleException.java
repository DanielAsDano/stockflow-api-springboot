package com.stockflow.api.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a business rule is violated (e.g., deleting a category that has products,
 * insufficient stock, invalid order state transition).
 * Maps to HTTP 422 Unprocessable Entity.
 */
public class BusinessRuleException extends StockFlowException {

    public BusinessRuleException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
