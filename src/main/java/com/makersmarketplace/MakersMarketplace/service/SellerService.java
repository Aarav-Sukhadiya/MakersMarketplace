package com.makersmarketplace.MakersMarketplace.service;

import com.makersmarketplace.MakersMarketplace.dto.seller.*;

import java.util.List;

public interface SellerService {

    /*
    Retrieves all seller profiles
     */
    List<SellerSummaryResponse> getAllSellers();

    /*
    Retrieves a seller profile by ID (404 if missing)
     */
    SellerResponse getSellerById(Long id);

    /*
    Create a new seller (409 on duplicate email / shop name)
     */
    SellerResponse createSeller(CreateSellerRequest request);

    /*
    Replace the complete seller profile
     */
    SellerResponse replaceSeller(Long id, UpdateSellerRequest request);

    /*
    Partially update a seller profile
     */
    SellerResponse updateSeller(Long id, PatchSellerRequest request);
}
