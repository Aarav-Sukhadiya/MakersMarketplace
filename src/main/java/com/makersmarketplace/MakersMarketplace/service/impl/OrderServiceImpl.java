package com.makersmarketplace.MakersMarketplace.service.impl;

import com.makersmarketplace.MakersMarketplace.dto.order.*;
import com.makersmarketplace.MakersMarketplace.exception.BadRequestException;
import com.makersmarketplace.MakersMarketplace.exception.ConflictException;
import com.makersmarketplace.MakersMarketplace.exception.ResourceNotFoundException;
import com.makersmarketplace.MakersMarketplace.mapper.OrderMapper;
import com.makersmarketplace.MakersMarketplace.model.*;
import com.makersmarketplace.MakersMarketplace.repository.CartRepository;
import com.makersmarketplace.MakersMarketplace.repository.OrderRepository;
import com.makersmarketplace.MakersMarketplace.repository.SellerRepository;
import com.makersmarketplace.MakersMarketplace.repository.ShopperRepository;
import com.makersmarketplace.MakersMarketplace.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ShopperRepository shopperRepository;
    private final SellerRepository sellerRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CartRepository cartRepository,
                            ShopperRepository shopperRepository,
                            SellerRepository sellerRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.shopperRepository = shopperRepository;
        this.sellerRepository = sellerRepository;
    }

    @Override
    public OrderResponse checkout(CheckoutRequest request) {
        Cart cart = cartRepository.findByShopper_Id(request.shopperId())
                .orElseThrow(() -> new ResourceNotFoundException("Shopper", request.shopperId()));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Seller seller = resolveCheckoutSeller(cart, request.sellerId());
        List<CartItem> lines = cart.getItems().stream()
                .filter(item -> item.getProduct().getSeller().getId().equals(seller.getId()))
                .toList();
        if (lines.isEmpty()) {
            throw new BadRequestException("Cart has no items from seller " + seller.getId());
        }

        // Check every line before changing anything, so a failed checkout leaves
        // the cart and all stock untouched.
        for (CartItem line : lines) {
            ensureAvailable(line.getProduct(), line.getQuantity());
        }

        Order order = new Order();
        order.setShopper(cart.getShopper());
        order.setSeller(seller);
        order.setStatus(OrderStatus.PLACED);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem line : lines) {
            Product product = line.getProduct();
            OrderItem orderItem = new OrderItem(product, line.getQuantity());
            order.addItem(orderItem);
            total = total.add(orderItem.getLineTotal());

            product.setStockQuantity(product.getStockQuantity() - line.getQuantity());
            cart.removeItem(line);
        }
        order.setTotalAmount(total);
        cart.setUpdatedAt(LocalDateTime.now());

        return OrderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        return OrderMapper.toResponse(orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrdersByShopperId(Long shopperId) {
        if (!shopperRepository.existsById(shopperId)) {
            throw new ResourceNotFoundException("Shopper", shopperId);
        }
        return orderRepository.findByShopper_IdOrderByPlacedAtDescIdDesc(shopperId).stream()
                .map(OrderMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrdersBySellerId(Long sellerId) {
        if (!sellerRepository.existsById(sellerId)) {
            throw new ResourceNotFoundException("Seller", sellerId);
        }
        return orderRepository.findBySeller_IdOrderByPlacedAtDescIdDesc(sellerId).stream()
                .map(OrderMapper::toSummary)
                .toList();
    }

    // ─── Helpers ──────────────────────────────────────────────────

    /**
     * One seller per checkout. With an explicit sellerId that seller is used;
     * without one, the cart must contain items from a single seller only.
     */
    private Seller resolveCheckoutSeller(Cart cart, Long sellerId) {
        if (sellerId != null) {
            return sellerRepository.findById(sellerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Seller", sellerId));
        }

        Set<Long> sellerIds = cart.getItems().stream()
                .map(item -> item.getProduct().getSeller().getId())
                .collect(Collectors.toSet());
        if (sellerIds.size() > 1) {
            throw new BadRequestException(
                    "Cart has items from more than one seller; send sellerId to choose which seller to check out");
        }
        return cart.getItems().get(0).getProduct().getSeller();
    }

    private void ensureAvailable(Product product, int quantity) {
        if (product.getStatus() != ProductStatus.PUBLISHED) {
            throw new ConflictException("Product '" + product.getName() + "' is no longer available");
        }
        if (product.getStockQuantity() < quantity) {
            throw new ConflictException("Only " + product.getStockQuantity() + " of '" + product.getName()
                    + "' left in stock, but " + quantity + " requested");
        }
    }
}
