package com.example.demo.dao;

import java.util.List;
import com.example.demo.model.OrderItem;

public interface OrderItemDAO {

    void save(OrderItem item);

    void update(OrderItem item);

    void delete(Long id);

    OrderItem findById(Long id);

    List<OrderItem> findAll();

    List<OrderItem> findByOrderId(Long orderId);
}
