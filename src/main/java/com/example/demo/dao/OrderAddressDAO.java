package com.example.demo.dao;

import java.util.List;
import com.example.demo.model.OrderAddress;

public interface OrderAddressDAO {
	
    OrderAddress save(OrderAddress orderAddress);
    void delete(Long id);

    OrderAddress findById(Long id);

    List<OrderAddress> findAll();
}
