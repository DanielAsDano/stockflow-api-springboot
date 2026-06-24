package com.stockflow.api.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception for all StockFlow business exceptions.
 * Each subclass defines its own HTTP status, ensuring the GlobalExceptionHandler
 * can map any StockFlowException to the correct response without a switch/case.
 */
@Getter
public abstract class StockFlowException extends RuntimeException {

    private final HttpStatus httpStatus;

    protected StockFlowException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
