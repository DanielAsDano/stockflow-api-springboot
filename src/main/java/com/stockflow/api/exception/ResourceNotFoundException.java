package com.stockflow.api.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a requested resource (Product, Category, etc.) is not found by ID.
 * Maps to HTTP 404.
 */
public class ResourceNotFoundException extends StockFlowException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s not found with id: %d", resourceName, id), HttpStatus.NOT_FOUND);
    }
}
