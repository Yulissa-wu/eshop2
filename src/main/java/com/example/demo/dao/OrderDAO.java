package com.example.demo.dao;

import java.util.List;

import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.model.User;

public interface OrderDAO {

    Order save(Order order);

    void update(Order order);

    void delete(Long id);

    Order findById(Long id);

    List<Order> findAll();

    List<Order> findByCustomerId(Long customerId);

	Order findLatestCartByCustomerId(Long customerId);
    
  
}
