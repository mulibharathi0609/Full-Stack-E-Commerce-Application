
package com.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.CartService;
import com.ecommerce.service.CustomUserDetails;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(
            CartService cartService,
            UserRepository userRepository) {
        this.cartService = cartService;
        this.userRepository = userRepository;
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getUserId();
        }

        throw new IllegalStateException("Invalid authenticated user");
    }

    @GetMapping
    public ResponseEntity<Cart> getCart(Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        return ResponseEntity.ok(cartService.getOrCreateCart(userId));
    }

    @PostMapping("/add")
    public ResponseEntity<CartItem> addToCart(
            Authentication authentication,
            @RequestParam Long productId,
            @RequestParam int quantity) {

        Long userId = getCurrentUserId(authentication);

        CartItem cartItem =
                cartService.addToCart(userId, productId, quantity);

        return new ResponseEntity<>(cartItem, HttpStatus.CREATED);
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartItem>> getCartItems(
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return ResponseEntity.ok(cartService.getCartItems(userId));
    }

    @DeleteMapping("/item/{itemId}")
    public ResponseEntity<String> removeFromCart(
            @PathVariable Long itemId) {

        cartService.removeFromCart(itemId);

        return ResponseEntity.ok("Item removed from cart successfully");
    }
}
