package com.example.demo.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dao.OrderAddressDAO;
import com.example.demo.dao.OrderDAO;
import com.example.demo.dao.OrderItemDAO;
import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.model.OrderAddress;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Payment;
import com.example.demo.model.User;
import com.example.demo.service.OrderService;
import java.util.ArrayList;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

	@Autowired
	private OrderDAO orderDAO;

	@Autowired
	private OrderItemDAO orderItemDAO;

	@Autowired
	private OrderService orderRepo;
	
	
	@Autowired
	private OrderAddressDAO orderAddressDAO;

	// ==================== 訂單 ====================

	@Override
	public void saveOrder(Order order) {
		// 若有 OrderItem，確保雙向關聯一致
		if (order.getItems() != null) {
			for (OrderItem item : order.getItems()) {
				item.setOrder(order);
			}
		}
		orderDAO.save(order);
	}

	@Override
	public void updateOrder(Long id, Order order) {
		if (order.getItems() != null) {
			for (OrderItem item : order.getItems()) {
				item.setOrder(order);
			}
		}
		orderDAO.update(order);
	}

	@Override
	public void deleteOrder(Long id) {
		orderDAO.delete(id);
	}

	@Override
	public Order getOrderById(Long id) {
		return orderDAO.findById(id);
	}

	@Override
	public List<Order> getAllOrders() {
		return orderDAO.findAll();
	}

	@Override
	public List<Order> getOrdersByCustomerId(Long customerId) {
		return orderDAO.findByCustomerId(customerId);
	}

	// ==================== 訂單項目 ====================

	@Override
	public List<OrderItem> getOrderItems(Long orderId) {
		return orderItemDAO.findByOrderId(orderId);
	}

	@Transactional
   public Order createOrder(User user, List<CartItem> cartItems, String recipientName,
                            String phone, String address, String PaymentType,
                            String accountNumber, String expiryDate) {

            // 1️⃣ 儲存訂單

            
           
            

            Order order = new Order();
            order.setCustomer(user.getCustomer());
            order.setStatus("Pending");
            order.setTotalAmount(123.45); // 或依購物車計算
            orderDAO.save(order);

            // 2️⃣ 建立一個地址物件
            OrderAddress orderAddress = new OrderAddress();
            orderAddress.setOrder(order);            // 關聯回訂單
            orderAddress.setRecipientName(recipientName);
            orderAddress.setPhone(phone);
            orderAddress.setStreetAddress(address); 
//            orderAddressDAO.save(orderAddress);
            List<OrderAddress> addresses = new ArrayList<>();
            addresses.add(orderAddress);
            
            
            // 2️⃣ 儲存訂單項目 (一個表一個 save)
            for (CartItem ci : cartItems) {
                OrderItem item = new OrderItem();
                item.setOrder(order);
                item.setProduct(ci.getProduct());
                item.setId(ci.getId());
                item.setQuantity(ci.getQuantity());
                 // 單筆存
                List<OrderItem> items = new ArrayList<>();
                items.add(item);
            }

            // 3️⃣ 儲存付款資訊
            Payment payment = new Payment();
            payment.setCustomer(user.getCustomer());// ✅ 若你的 Payment 有 order 欄位

            payment.setPaymentType(PaymentType);
            payment.setAccountNumber(accountNumber);
            List<Payment> payments = new ArrayList<Payment>();
            payments.add(payment);

            return order;

	}
}