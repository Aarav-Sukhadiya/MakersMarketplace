package com.makersmarketplace.MakersMarketplace.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a request is well-formed JSON but asks for something the API
 * does not allow, e.g. blanking a required field in a PATCH or checking out
 * an empty cart. Mapped to 400.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
