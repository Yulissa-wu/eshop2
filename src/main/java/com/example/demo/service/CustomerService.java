package com.example.demo.service;

import java.util.List;
import com.example.demo.model.Customer;
import com.example.demo.model.User;

public interface CustomerService {

    void save(Customer customer);

    void update(Customer customer);

    void delete(Long id);

    Customer findById(Long id);

    List<Customer> findAll();

    Customer findByEmail(String email);

	Object getAllCustomer();

	void updateCustomer(Long id, Customer customer);

	void saveCustomer(Customer customer);

	void deleteCustomer(Long id);

	Customer getCustomerById(Long id);

	Customer findByUser(User user);
	
	Customer findByCustomerId(Long id);
}
