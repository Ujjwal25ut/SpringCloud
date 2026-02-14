package com.ujjwal.springcloud.orderservice.repository;

import com.ujjwal.springcloud.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStatus(Order.OrderStatus status);
}
