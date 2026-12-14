
package com.ecommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find all orders belonging to a particular user
    List<Order> findByUserId(Long userId);

}
