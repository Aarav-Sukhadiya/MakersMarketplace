package com.makersmarketplace.MakersMarketplace.model;

/**
 * Lifecycle of a listing. Only PUBLISHED products are visible to shoppers and
 * can be added to a cart. ARCHIVED products stay in the database so existing
 * order history keeps pointing at them.
 */
public enum ProductStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED
}
