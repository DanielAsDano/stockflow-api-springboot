package com.stockflow.api.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when attempting to create/update a resource with a value that already exists
 * (e.g., duplicate SKU, duplicate category name).
 * Maps to HTTP 409 Conflict.
 */
public class DuplicateResourceException extends StockFlowException {

    public DuplicateResourceException(String resourceName, String field, String value) {
        super(
                String.format("%s already exists with %s: '%s'", resourceName, field, value),
                HttpStatus.CONFLICT
        );
    }
}
