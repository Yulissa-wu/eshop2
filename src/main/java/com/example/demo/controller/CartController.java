package com.example.demo.controller;

import com.example.demo.dao.CartDAO;
import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Customer;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.service.CartItemService;
import com.example.demo.service.CartService;
import com.example.demo.service.CustomerService;
import com.example.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.transaction.Transactional;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private CustomerService customerService;

    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Long productId,
                            @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                            HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/auth/login";

        Customer customer = customerService.findByUser(user);
        if (customer == null) {
            customer = new Customer();
            customer.setUser(user);
            customerService.save(customer);
        }

        cartService.addProductToCart(customer, productId, quantity);
        return "redirect:/cart/view";
    }

    @GetMapping("/view")
    public String viewCart(HttpSession session, Model model) {
        Object obj = session.getAttribute("currentUser");
        if (!(obj instanceof User)) return "redirect:/auth/login";
        User user = (User) obj;

        // 取得 Customer
        Customer customer = customerService.findByUser(user);
        if (customer == null) return "redirect:/auth/login";

        // ✅ 使用 service 層的方法，確保 cart 和 product 已初始化
        List<CartItem> cartItems = cartService.getCartItems(customer);

        // ✅ 放到 model 給前端用
        model.addAttribute("cartItems", cartItems);

        // ✅ 計算總價
        BigDecimal total = cartItems.stream()
                .map(i -> i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("total", total);

        return "cart"; // cart.html (或 cart.jsp)
    }

    @PostMapping("/update/{id}")
    public String updateQuantity(@PathVariable("id") Long productId,
                                 @RequestParam("quantity") int quantity,
                                 HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/auth/login";

        Customer customer = customerService.findByUser(user);
        if (customer == null) return "redirect:/auth/login";

        cartService.updateCartItemQuantity(customer, productId, quantity);
        return "redirect:/cart/view";
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable("id") Long productId,
                                 HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/auth/login";

        Customer customer = customerService.findByUser(user);
        if (customer == null) return "redirect:/auth/login";

        cartService.removeProductFromCart(customer, productId);
        return "redirect:/cart/view";
    }

    @GetMapping("/clear")
    public String clearCart(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/auth/login";

        Customer customer = customerService.findByUser(user);
        if (customer != null) {
            cartService.clearCart(customer);  // ✅ 呼叫 service 清空購物車
        }

        return "redirect:/cart/view";
}
}
