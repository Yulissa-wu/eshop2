package com.example.demo.service.impl;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.dao.OrderAddressDAO;
import com.example.demo.dao.OrderDAO;
import com.example.demo.dao.OrderItemDAO;
import com.example.demo.model.Cart;

import com.example.demo.model.CartItem;
import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import com.example.demo.model.OrderAddress;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Payment;
import com.example.demo.model.PaymentOrderAddress;
import com.example.demo.model.User;
import com.example.demo.service.CartService;
import com.example.demo.service.CustomerService;
import com.example.demo.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

	@Autowired
	private CustomerService customerService;

	@Autowired
	private CartService cartService;

	@Autowired
	private OrderService orderService;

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
	public Order createOrder(User user, List<CartItem> cartItems, String recipientName, String phone, String address,
			String PaymentType, String accountNumber, String expiryDate) {

		// 1️⃣ 儲存訂單
		Order order = new Order();
		order.setCustomer(user.getCustomer());
		order.setStatus("Pending");
		order.setId(order.getId());
		order.setItems(new ArrayList<>());
		


		// 2️⃣ 建立一個地址物件

		
//            orderAddressDAO.save(orderAddress);
		

		List<OrderItem> items = new ArrayList<>();
		// 2️⃣ 儲存訂單項目 (一個表一個 save)
		for (CartItem ci : cartItems) {
			OrderItem item = new OrderItem();
			item.setOrder(order);
			item.setProduct(ci.getProduct());
			item.setQuantity(ci.getQuantity());
			item.setPrice(ci.getProduct().getPrice());
			// 單筆存

			items.add(item);
		}
		order.setItems(items);
		order.setTotalAmount(calculateTotalAmount(order));
		Customer customer = user.getCustomer();
		Payment payment = new Payment();
		payment.setId(payment.getId());
		payment.setPaymentType(PaymentType);
		payment.setAccountNumber(accountNumber);
		payment.setExpiryDate(expiryDate);
		payment.setProvider("");// ✅ 字串轉 LocalDate
//		payment.setCustomer(customer); 
		
		List<Payment> payments = new ArrayList<Payment>();
		payments.add(payment);
		payment.setCustomer(customer);
		customer.setPayments(payments);
		order.setPayment(payment);
		// 3️⃣ 儲存付款資訊
		OrderAddress orderAddress = new OrderAddress();
		orderAddress.setRecipientName(recipientName);
		orderAddress.setPhone(phone);
		orderAddress.setStreetAddress(address);
		orderAddress.setId(orderAddress.getId());
		orderAddress.setCity("");
		orderAddress.setCountry("");
		orderAddress.setDistrict("");
		orderAddress.setPostalCode("");
		orderAddress.setOrder(order);
		List<OrderAddress> addresses = new ArrayList<>();
		addresses.add(orderAddress);
		order.setAddresses(addresses);
//            order.set
		orderDAO.save(order);
		return order;
	}

	

	    @Override
	    public Order submitOrder(@ModelAttribute("paymentOrderAddress") PaymentOrderAddress paymentOrderAddress,
				HttpSession session, Model model) {
	        

	            // 1️⃣ 取得使用者
	            User user = (User) session.getAttribute("currentUser");
	            if (user == null) {
	                throw new RuntimeException("使用者未登入");
	            }

	            // 2️⃣ 找到對應的客戶
	            Customer customer = customerService.findByUser(user);
	            if (customer == null) {
	                throw new RuntimeException("找不到對應的客戶資料");
	            }

	            // 3️⃣ 取得購物車與商品
	            Cart cart = cartService.findByCustomerId(customer.getId());
	            if (cart == null || cart.getItems().isEmpty()) {
	                throw new RuntimeException("購物車是空的");
	            }

	            List<CartItem> cartItems = cart.getItems();

	            // 4️⃣ 建立訂單物件
	            Order order = createOrder(
	                user,
	                cartItems,
	                paymentOrderAddress.getRecipientName(),
	                paymentOrderAddress.getPhone(),
	                paymentOrderAddress.getStreetAddress(),
	                paymentOrderAddress.getPaymentType(),
	                paymentOrderAddress.getAccountNumber(),
	                paymentOrderAddress.getExpiryDate()
	                
	            );

	            // 5️⃣ 使用 DAO 儲存訂單
	            orderDAO.save(order);

	            // 6️⃣ 清空購物車
	            cartService.clearCart(customer);

	            // 7️⃣ 回傳訂單結果
	            return order;
	        }
	    
	    public List<Order> findByCustomerId(Long customerId) {
	        // 透過 DAO 拿資料庫資料
	        return orderDAO.findByCustomerId(customerId);
	    }
	    public Order findLatestCartByCustomerId(Long customerId) {
	        return orderDAO.findLatestCartByCustomerId(customerId);
	    }
		public BigDecimal calculateTotalAmount(Order order) {
		    BigDecimal total = BigDecimal.ZERO;

		    for (OrderItem item : order.getItems()) {
		        BigDecimal price = item.getPrice(); // 或 item.getProduct().getPrice()
		        BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());
		        BigDecimal subtotal = price.multiply(quantity); // 單個商品小計
		        total = total.add(subtotal); // 累加到總金額
		    }

		    order.setTotalAmount(total); // 更新 Order 的 totalAmount
		    return total;
		}
		@Override
	    public Order findById(Long id) {
	        Order order = orderDAO.findById(id);
	        if (order == null) {
	            throw new RuntimeException("Order not found with id = " + id);
	        }
	        return order;
		
		}
		
}
