package com.example.demo.dao.impl;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dao.OrderAddressDAO;
import com.example.demo.model.OrderAddress;

@Repository
@Transactional
public class OrderAddressDAOimpl implements OrderAddressDAO {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public OrderAddress save(OrderAddress orderAddress) {
        getCurrentSession().saveOrUpdate(orderAddress);
        return orderAddress;
    }

    @Override
    public void delete(Long id) {
        OrderAddress orderAddress = findById(id);
        if (orderAddress != null) {
            getCurrentSession().delete(orderAddress);
        }
    }

    @Override
    public OrderAddress findById(Long id) {
        return getCurrentSession().get(OrderAddress.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<OrderAddress> findAll() {
        return getCurrentSession().createQuery("FROM OrderAddress").list();
    }
}
