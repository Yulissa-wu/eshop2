package com.example.demo.controller;

import com.example.demo.model.Cart;
import com.example.demo.model.OrderItem;
import com.example.demo.model.CartItem;
import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import com.example.demo.model.OrderAddress;
import com.example.demo.model.OrderItem;
import com.example.demo.model.PaymentOrderAddress;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.service.CartItemService;
import com.example.demo.service.CartService;
import com.example.demo.service.CustomerService;
import com.example.demo.service.OrderService;
import com.example.demo.service.UserService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;
import javax.transaction.Transactional;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/order")
public class OrderController {

	@Autowired
	private OrderService orderService;

	@Autowired
	private CartService cartService;
	@Autowired
	private CustomerService customerService;
	@Autowired
	private SessionFactory sessionFactory;

	@GetMapping("/orderdetails/{id}")
	public String getOrderDetail(@PathVariable Long id, Model model) {

		Order order = orderService.findById(id);
		model.addAttribute("order", order);

		return "order-detail";
	}

	@PostMapping("/checkout")
	public String submitOrder(@ModelAttribute("paymentOrderAddress") PaymentOrderAddress paymentOrderAddress,
			HttpSession session, Model model) {
		model.addAttribute("paymentOrderAddress", new PaymentOrderAddress());
		orderService.submitOrder(paymentOrderAddress, session, model);
		// User user = (User) session.getAttribute("currentUser");
//      
//      Customer customer = customerService.findByUser(user);
//      Cart cart = cartService.findByCustomerId(cusstomer.getId());
//      List<CartItem> cartItems = cart.getItems();   
//      Order order = orderService.createOrder(
//              user, cartItems, paymentOrderAddress.getRecipientName(), paymentOrderAddress.getPhone(), paymentOrderAddress.getStreetAddress(),paymentOrderAddress.getPaymentType(),paymentOrderAddress.getAccountNumber(), paymentOrderAddress.getExpiryDate());
//      
//
//      
//      // 清空購物車
//      cartService.clearCart(user.getCustomer());

//      model.addAttribute("order", order);

		User user = (User) session.getAttribute("currentUser");
		Long customerId = null;
		if (user != null && user.getCustomer() != null) {
			customerId = user.getCustomer().getId();
		}
//		Cart latestCart = null;

		// orderService.findByCustomerId(customerId);

		List<Order> orders = orderService.findByCustomerId(customerId);
		model.addAttribute("orders", orders);

//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//        String formattedDate = order.getCreatedAt().format(formatter);

//		totalAmount =   

		return "redirect:/order/orderlist"; // 對應 order-success.html
	}

	@GetMapping("/checkout")
	public String checkoutForm(Model model) {
		model.addAttribute("paymentOrderAddress", new PaymentOrderAddress());

		return "checkout";
	}

//  @PostMapping("/submit")
//  public String submitOrder(@ModelAttribute Order order,HttpSession session) {
//      // 1️⃣ 取購物車商品
//      List<CartItem> cartItems = cartService.getAllCartItems();
//
//      // 2️⃣ 將購物車商品加入訂單
//      for(CartItem c : cartItems) {
//          OrderItem item = new OrderItem();
//          item.setPrice(c.getProduct().getPrice());          
//          item.setQuantity(c.getQuantity());
//          item.getProduct().getName();
//          item.getProduct().getImages().getImageUrl();
//          }
//
//      // 3️⃣ 儲存訂單
//      orderService.saveOrder(order);
//      User user = (User) session.getAttribute("user");
//
//      // 4️⃣ 清空購物車
//      cartService.clearCart(user.getCustomer());

//      return "redirect:/order-list";
//  }

//  @GetMapping("/success")
//  public String orderSuccess() {
//      return "order-success";
//  }

	@GetMapping("/orderlist")
	@Transactional
	public String showOrderList(@RequestParam(defaultValue = "1") int page, Model model, HttpSession session) {

		User user = (User) session.getAttribute("currentUser");
		if (user == null || user.getCustomer() == null) {
			return "redirect:/auth/login";
		}

		Long customerId = user.getCustomer().getId();
		List<Order> orders = orderService.findByCustomerId(customerId);

		model.addAttribute("orders", orders);

		int pageSize = 10;
		int offset = (page - 1) * pageSize;

		String sql = "FROM Order o WHERE o.customer.id = :cid ORDER BY o.createdAt DESC";

		List<Order> pageorders = sessionFactory.getCurrentSession().createQuery(sql, Order.class)
				.setParameter("cid", customerId).setFirstResult(offset).setMaxResults(pageSize).list();

		long totalCount = sessionFactory.getCurrentSession()
				.createQuery("SELECT COUNT(o) FROM Order o WHERE o.customer.id = :cid", Long.class)
				.setParameter("cid", customerId).uniqueResult();

		int totalPages = (int) Math.ceil((double) totalCount / pageSize);

		model.addAttribute("pageorders", pageorders);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", totalPages);

		return "order-list";
	}

	@PostMapping("/orderlist")
	public String showOrderListPost(Model model, HttpSession session) {

		User user = (User) session.getAttribute("currentUser");
		if (user == null || user.getCustomer() == null) {
			return "redirect:/auth/login";
		}

		Long customerId = user.getCustomer().getId();
		List<Order> orders = orderService.findByCustomerId(customerId);

		model.addAttribute("orders", orders);

		// 為了避免網址維持在 /order/checkout
		return "order-list";
	}

	// 提交訂單
//    @PostMapping("/checkout/submit")
//    public String submitOrder(Order order, HttpSession session, Model model) {
//        // 這裡可以把 order 存到資料庫
//        System.out.println("收到訂單：" + order);
//
//        // 清空購物車
//        session.removeAttribute("cart");
//
//        model.addAttribute("message", "訂單已送出！");
//        return "checkout-success"; // 可顯示成功訊息的頁面
//    }

	@GetMapping("/add")
	public String showAddForm(Model model) {
		model.addAttribute("order", new User());
		return "add-order";
	}

	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable("id") Long id, Model model) {
		Order order = orderService.getOrderById(id);
		model.addAttribute("Order", order);
		return "edit-order"; // 對應 /WEB-INF/views/edit-user.html
	}

	@PostMapping("/update/{id}")
	public String updateUser(@PathVariable("id") Long id, @ModelAttribute("order") Order order) {
		orderService.updateOrder(id, order);
		return "redirect:/order";
	}

	@PostMapping("/save")
	public String saveUser(@ModelAttribute Order order) {
		orderService.saveOrder(order);
		return "redirect:/order";
	}

	@GetMapping("/delete/{id}")
	public String deleteUser(@PathVariable("id") Long id) {
		orderService.deleteOrder(id);
		return "redirect:/order";
	}
}