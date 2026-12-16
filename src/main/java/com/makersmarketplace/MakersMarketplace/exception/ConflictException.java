package com.makersmarketplace.MakersMarketplace.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a request clashes with the current state: a duplicate email or
 * shop name, a product that is not available, or not enough stock at checkout.
 * Mapped to 409 Conflict.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
