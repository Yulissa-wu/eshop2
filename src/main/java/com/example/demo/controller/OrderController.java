package com.example.demo.controller;
import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import com.example.demo.model.OrderAddress;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.service.CartItemService;
import com.example.demo.service.CartService;
import com.example.demo.service.CustomerService;
import com.example.demo.service.OrderService;
import com.example.demo.service.UserService;



import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;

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
    
 
    
    @GetMapping
    public String listOrder(Model model) {
        model.addAttribute("order", orderService.getAllOrders());
        return "checkout";
    }
    
  @PostMapping("/checkout")
  public String submitOrder(@RequestParam String recipientName,
                            @RequestParam String phone,
                            @RequestParam String address,
                            @RequestParam String paymentMethod,
                            @RequestParam(required = false) String cardNumber,
                            @RequestParam(required = false) String expiryDate,
                            HttpSession session,
                            Model model) {

      User user = (User) session.getAttribute("user");
      Cart cart = cartService.getCartWithProducts(user);
      List<CartItem> cartItems = cart.getItems();   
      Order order = orderService.createOrder(
              user, cartItems, recipientName, phone, address, paymentMethod, cardNumber, expiryDate);
      

      
      // 清空購物車
      cartService.clearCart(cart);

      model.addAttribute("order", order);
      return "order-success";  // 對應 order-success.html
  }


  @GetMapping("/checkout")
  public String checkoutForm(Model model) {
      model.addAttribute("cartItems", cartService.getAllCartItems());
      model.addAttribute("order", new Order());
      return "checkout";
  }

  @PostMapping("/submit")
  public String submitOrder(@ModelAttribute Order order) {
      // 1️⃣ 取購物車商品
      List<CartItem> cartItems = cartService.getAllCartItems();

      // 2️⃣ 將購物車商品加入訂單
      for(CartItem c : cartItems) {
          OrderItem item = new OrderItem();
          item.setPrice(c.getProduct().getPrice());          
          item.setQuantity(c.getQuantity());
          item.getProduct().getName();
          item.getProduct().getImages().getImageUrl();
          }

      // 3️⃣ 儲存訂單
      orderService.saveOrder(order);

      // 4️⃣ 清空購物車
      cartService.clearCart();

      return "redirect:/order/success";
  }

  @GetMapping("/success")
  public String orderSuccess() {
      return "order-success";
  }




        
     @PostMapping("/orderlist")
     public String showCheckoutPage1(Model model, HttpSession session) {
    	 model.addAttribute("order", orderService.getAllOrders());
//        cartItemService.saveCartItem(cartItem);
//        orderDetailService.saveOrderDetail(orderDetail);
//        model.addAttribute("user", orderDetail);
//        model.addAttribute("cartItems", cartItems);
                return "order-list";       
//    	//   從 session 取出購物車
//        List<CartItem> cartItems = (List<CartItem>) session.getAttribute("cartIte");
//        if (cartItems == null) {
//            cartItems = new ArrayList<>();
//        }
//        model.addAttribute("cartItems", cartItems);
//
//        // 計算總價
//        int totalPrice = cartItems.stream()
//                .mapToInt(item -> item.getQuantity() * item.getPrice())
//                .sum();
//        model.addAttribute("totalPrice", totalPrice);
//
//        // 建立 Order 表單對象
//        model.addAttribute("order", new Order());
//        return "checkout";  // 對應 order.html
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