package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.User;

public interface OrderService {

    // ========== 訂單 CRUD ==========
    void saveOrder(Order order);

    void updateOrder(Long id,Order order);

    void deleteOrder(Long id);

    Order getOrderById(Long id);

    List<Order> getAllOrders();

    List<Order> getOrdersByCustomerId(Long customerId);

    // ========== 訂單項目 ==========
    List<OrderItem> getOrderItems(Long orderId);
    
    Order createOrder(User user,
            List<CartItem> cartItems,
            String recipientName,
            String phone,
            String address,
            String paymentType,
            String accountNumber,
            String expiryDate);
}
