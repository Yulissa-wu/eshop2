package com.example.demo.dao.impl;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dao.OrderItemDAO;
import com.example.demo.model.OrderItem;

@Repository
@Transactional
public class OrderItemDAOImpl implements OrderItemDAO {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public void save(OrderItem item) {
        getSession().save(item);
    }

    @Override
    public void update(OrderItem item) {
        getSession().update(item);
    }

    @Override
    public void delete(Long id) {
        OrderItem item = findById(id);
        if (item != null) {
            getSession().delete(item);
        }
    }

    @Override
    public OrderItem findById(Long id) {
        return getSession().get(OrderItem.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<OrderItem> findAll() {
        return getSession().createQuery("FROM OrderItem").list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<OrderItem> findByOrderId(Long orderId) {
        String hql = "FROM OrderItem i WHERE i.order.id = :orderId";
        Query<OrderItem> query = getSession().createQuery(hql);
        query.setParameter("orderId", orderId);
        return query.list();
    }
}
