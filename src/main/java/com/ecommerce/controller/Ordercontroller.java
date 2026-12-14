
package com.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.entity.Order;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class Ordercontroller {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public Ordercontroller(
            OrderService orderService,
            UserRepository userRepository) {

        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    private Long getCurrentUserId(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"))
                .getId();
    }

    // Create Order From Cart
    @PostMapping("/from-cart")
    public ResponseEntity<?> createOrderFromCart(
            Authentication authentication) {

        try {
            Long userId = getCurrentUserId(authentication);

            Order order = orderService.createOrderFromCart(userId);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(order);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }

    // Get My Orders
    @GetMapping
    public ResponseEntity<List<Order>> getMyOrders(
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return ResponseEntity.ok(
                orderService.getAllOrdersByUserId(userId));
    }

    // Get Order By ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        Order order = orderService.getOrderById(id);

        if (!userId.equals(order.getUserId())) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        return ResponseEntity.ok(order);
    }

    // Update Order Status
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Order order,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        Order existingOrder = orderService.getOrderById(id);

        if (!userId.equals(existingOrder.getUserId())) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        Order updatedOrder = orderService.updateOrderStatus(
                id, order.getStatus());

        return ResponseEntity.ok(updatedOrder);
    }

    // Delete Order
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrder(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        Order order = orderService.getOrderById(id);

        if (!userId.equals(order.getUserId())) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("You cannot delete another user's order");
        }

        orderService.deleteOrder(id);

        return ResponseEntity.ok("Order deleted successfully");
    }
}
