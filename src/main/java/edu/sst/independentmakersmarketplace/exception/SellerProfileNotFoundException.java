package edu.sst.independentmakersmarketplace.exception;

public class SellerProfileNotFoundException extends RuntimeException {

    public SellerProfileNotFoundException(Long id) {
        super("Seller profile with id " + id + " not found");
    }
}
