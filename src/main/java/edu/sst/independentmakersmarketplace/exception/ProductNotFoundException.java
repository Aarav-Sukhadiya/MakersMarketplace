package edu.sst.independentmakersmarketplace.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Listing with id " + id + " not found");
    }
}
