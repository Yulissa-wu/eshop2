package com.example.demo.dao.impl;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dao.OrderDAO;
import com.example.demo.model.Order;

@Repository
@Transactional
public class OrderDAOImpl implements OrderDAO {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public Order save(Order order) {
        getSession().saveOrUpdate(order); // 使用 Hibernate Session
        return order;
    }

    @Override
    public void update(Order order) {
        getSession().update(order);
    }

    @Override
    public void delete(Long id) {
        Order order = findById(id);
        if (order != null) {
            getSession().delete(order);
        }
    }

    @Override
    public Order findById(Long id) {
        return getSession().get(Order.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Order> findAll() {
        return getSession().createQuery("FROM Order").list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Order> findByCustomerId(Long customerId) {
        String hql = "FROM Order o WHERE o.customer.id = :customerId";
        Query<Order> query = getSession().createQuery(hql);
        query.setParameter("customerId", customerId);
        return query.list();
    }
}
