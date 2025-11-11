package com.example.demo.service.impl;

import java.util.List;

import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.hibernate.Session;

import com.example.demo.dao.CustomerDAO;
import com.example.demo.model.Customer;
import com.example.demo.model.User;
import com.example.demo.service.CustomerService;
import org.hibernate.SessionFactory;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerDAO customerDAO;
    @Autowired
    SessionFactory sessionFactory;

    @Override
    public void save(Customer customer) {
        customerDAO.save(customer);
    }

    @Override
    public void update(Customer customer) {
        customerDAO.update(customer);
    }

    @Override
    public void delete(Long id) {
        Customer existing = customerDAO.findById(id);
        if (existing != null) {
            customerDAO.delete(existing);
        }
    }

    @Override
    public Customer findById(Long id) {
        return customerDAO.findById(id);
    }

    @Override
    public List<Customer> findAll() {
        return customerDAO.findAll();
    }

    @Override
    public Customer findByEmail(String email) {
        return customerDAO.findByEmail(email);
    }

	@Override
	public Object getAllCustomer() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void updateCustomer(Long id, Customer customer) {
		// TODO Auto-generated method stub
		
	}

	public void saveCustomer(Customer customer) {
		customerDAO.save(customer); // Spring Data JPA
	}

	@Override
	public void deleteCustomer(Long id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Customer findByCustomerId(Long id) {
	    // 取得 Hibernate Session
	    Session session = sessionFactory.getCurrentSession();

	    // 根據主鍵查詢 Customer
	    return session.get(Customer.class, id);
	}


	@Override
	public Customer findByUser(User user) {
	    Session session = sessionFactory.getCurrentSession();
	    Query<Customer> query = session.createQuery("FROM Customer WHERE user = :user", Customer.class);
	    query.setParameter("user", user);
	    return query.uniqueResult();
	}

	@Override
	public Customer getCustomerById(Long id) {
		// TODO Auto-generated method stub
		return null;
	}
}
