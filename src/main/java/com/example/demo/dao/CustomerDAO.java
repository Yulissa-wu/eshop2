package com.example.demo.dao;

import java.util.List;

import com.example.demo.model.Cart;
import com.example.demo.model.Customer;
import com.example.demo.model.User;

public interface CustomerDAO {

    void save(Customer customer);

    void update(Customer customer);

    void delete(Customer customer);

    Customer findById(Long id);

    List<Customer> findAll();

    Customer findByEmail(String email);

	Cart findByCart(Cart cart);

	void delete(Long id);

	Customer findByCustomerName(String customerName);

	Customer findByUser(User user);
	
	Customer findByCustomerId(Long id);

	}
