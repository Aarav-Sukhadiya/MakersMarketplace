package com.makersmarketplace.MakersMarketplace.service;

import com.makersmarketplace.MakersMarketplace.dto.shopper.*;

import java.util.List;

public interface ShopperService {

    List<ShopperSummaryResponse> getAllShoppers();

    /* 404 if the shopper does not exist */
    ShopperResponse getShopperById(Long id);

    /* Creates the shopper and their empty cart (409 on duplicate email) */
    ShopperResponse createShopper(CreateShopperRequest request);

    ShopperResponse replaceShopper(Long id, UpdateShopperRequest request);

    ShopperResponse updateShopper(Long id, PatchShopperRequest request);
}
