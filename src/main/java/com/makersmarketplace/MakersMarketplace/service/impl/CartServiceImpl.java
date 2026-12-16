package com.makersmarketplace.MakersMarketplace.service.impl;

import com.makersmarketplace.MakersMarketplace.dto.cart.*;
import com.makersmarketplace.MakersMarketplace.exception.ConflictException;
import com.makersmarketplace.MakersMarketplace.exception.ResourceNotFoundException;
import com.makersmarketplace.MakersMarketplace.mapper.CartMapper;
import com.makersmarketplace.MakersMarketplace.model.Cart;
import com.makersmarketplace.MakersMarketplace.model.CartItem;
import com.makersmarketplace.MakersMarketplace.model.Product;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;
import com.makersmarketplace.MakersMarketplace.repository.CartRepository;
import com.makersmarketplace.MakersMarketplace.repository.ProductRepository;
import com.makersmarketplace.MakersMarketplace.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartServiceImpl(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(Long shopperId) {
        return CartMapper.toResponse(findCart(shopperId));
    }

    @Override
    public CartResponse addItem(Long shopperId, AddCartItemRequest request) {
        Cart cart = findCart(shopperId);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", request.productId()));

        if (product.getStatus() != ProductStatus.PUBLISHED) {
            throw new ConflictException("Product " + product.getId() + " is not available for sale");
        }

        // Adding to the cart does not reserve stock; stock is checked at checkout.
        Optional<CartItem> existing = findLine(cart, product.getId());
        if (existing.isPresent()) {
            CartItem line = existing.get();
            line.setQuantity(line.getQuantity() + request.quantity());
        } else {
            cart.addItem(new CartItem(product, request.quantity()));
        }
        cart.setUpdatedAt(LocalDateTime.now());

        return CartMapper.toResponse(cartRepository.save(cart));
    }

    @Override
    public CartResponse updateItem(Long shopperId, Long productId, UpdateCartItemRequest request) {
        Cart cart = findCart(shopperId);
        CartItem line = findLine(cart, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item for product", productId));

        line.setQuantity(request.quantity());
        cart.setUpdatedAt(LocalDateTime.now());

        return CartMapper.toResponse(cartRepository.save(cart));
    }

    @Override
    public CartResponse removeItem(Long shopperId, Long productId) {
        Cart cart = findCart(shopperId);
        CartItem line = findLine(cart, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item for product", productId));

        cart.removeItem(line);
        cart.setUpdatedAt(LocalDateTime.now());

        return CartMapper.toResponse(cartRepository.save(cart));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    /** Every shopper has a cart, so a missing cart means the shopper does not exist. */
    private Cart findCart(Long shopperId) {
        return cartRepository.findByShopper_Id(shopperId)
                .orElseThrow(() -> new ResourceNotFoundException("Shopper", shopperId));
    }

    private Optional<CartItem> findLine(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
    }
}
