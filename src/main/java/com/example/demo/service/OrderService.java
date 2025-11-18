package com.example.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.PaymentOrderAddress;
import com.example.demo.model.User;

public interface OrderService {

    // ========== 訂單 CRUD ==========
    void saveOrder(Order order);

    void updateOrder(Long id,Order order);

    void deleteOrder(Long id);

    Order getOrderById(Long id);
    
    List<Order> findByCustomerId(Long customerId);
    
    Order findById(Long id);

    List<Order> getAllOrders();

    List<Order> getOrdersByCustomerId(Long customerId);

    // ========== 訂單項目 ==========
    List<OrderItem> getOrderItems(Long orderId);
    
    Order findLatestCartByCustomerId(Long customerId);
    
    Order createOrder(User user,
            List<CartItem> cartItems,
            String recipientName,
            String phone,
            String address,
            String paymentType,
            String accountNumber,
            String expiryDate);
    Order submitOrder(@ModelAttribute("paymentOrderAddress") PaymentOrderAddress paymentOrderAddress,HttpSession session, Model model);

}
