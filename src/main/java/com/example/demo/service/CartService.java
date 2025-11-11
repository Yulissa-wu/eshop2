package com.example.demo.service;

import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.Customer;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.model.Cart;

import java.math.BigDecimal;
import java.util.List;

public interface CartService {

	List<Cart> getAllCart();

	Cart getCartById(Long id);

	void saveCart(CartItem item);

	void updateCart(Long id, Cart updatedCart);

	void deleteCart(Cart cart);

	void addProductToCart(Customer customer, Product product, int quantity);

	List<CartItem> getAllCartItemsByUser(Long userId); // ✅ 這行必須存在

	Cart findByCustomerId(Long id);

	void saveCartItem(Long cartId, CartItem cartItem);

	List<CartItem> findByCart(Cart cart);

	void saveCart(Cart cart);

	List<CartItem> getAllCartItems();

	CartItem getCartItemById(Long cartItemId);

	void deleteCart(Long id);

	
	Cart getOrCreateCart(Customer customer);
    void addProductToCart(Customer customer, Long productId, int quantity);
    void updateCartItemQuantity(Customer customer, Long productId, int quantity);
    void removeProductFromCart(Customer customer, Long productId);

    List<CartItem> getCartItems(Customer customer);

	Cart getCartWithProducts(User user);

	void clearCart(Cart cart);

	void clearCart();

	void clearCart(Customer customer);
	

}
