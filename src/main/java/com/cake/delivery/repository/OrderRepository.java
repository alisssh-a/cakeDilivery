package com.cake.delivery.repository;

import com.cake.delivery.entity.Order;
import com.cake.delivery.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClient(User client);
    List<Order> findByStatus(String status);
    List<Order> findByConfectioner(User confectioner);
    List<Order> findByCourier(User courier);
    List<Order> findByStatusIn(List<String> statuses);
    List<Order> findByStatusOrderByIdAsc(String status);
}