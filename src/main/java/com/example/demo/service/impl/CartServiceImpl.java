package com.example.demo.service.impl;

import com.example.demo.dao.CartDAO;
import java.util.Iterator;

import com.example.demo.dao.CartItemDAO;
import com.example.demo.dao.ProductDAO;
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
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import javax.persistence.TypedQuery;
import javax.servlet.http.HttpSession;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartDAO cartRepository;
    
    @Autowired
    private CartItemDAO cartItemRepository;
    
    @Autowired
    private ProductDAO productDAO;
    
    @Autowired
    private CartItemService cartItemService;
    
    @Autowired
    private ProductService productService;
    

        
    @Override
    public List<CartItem> getAllCartItems() {
        return cartItemRepository.findAll();
    }

    @Override
    public List<Cart> getAllCart() {
        return cartRepository.findAll();
    }

    @Override
    public Cart getCartById(Long id) {
        return cartRepository.findById(id);
    }

    @Override
    public void saveCart(Cart cart) {
    	cartRepository.save(cart);
    }

    @Override
    public void updateCart(Long id, Cart updatedCart) {
    	Cart existingCart = cartRepository.findById(id);
        if (existingCart != null) {
//            existingCart.setCart_name(updatedCart.getCart_name());
//            existingCart.setCart_price(updatedCart.getCart_price());
            cartRepository.save(existingCart);
        }
    }

    @Override
    @Transactional
    public void deleteCart(Long id) {
        // 1️⃣ 從資料庫撈出 Cart
        Cart cart = cartRepository.findById(id);
//        if (cart != null) {
            // 2️⃣ 先刪除 Cart 底下所有 CartItem，避免 cascade 衝突
//            if (cart.getItems() != null) {
//                for (CartItem item : cart.getItems()) {
//                	cartRepository.delete(item.getId()); // 逐一刪除 CartItem
//                }
//                cart.getItems().clear();
//            }

            // 3️⃣ 刪除 Cart
            cartRepository.delete(cart); // DAO 內用 EntityManager 或 Hibernate 刪除資料庫
        }
    



    @Override
    public void addProductToCart(Customer customer, Product product, int quantity) {
        Cart cart = getByCustomerId(customer);

        if (cart.getItems() == null) {
            cart.setItems(getAllCartItems());
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cart.getItems().add(newItem);
            cartItemRepository.save(newItem); // ✅ 寫入資料庫
        }

        cartRepository.save(cart);
    }

    private Cart getByCustomerId(Customer customer) {
		// TODO Auto-generated method stub
		return null;
	}

	private Cart getCartByCustomer(Customer customer) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
    public List<CartItem> getAllCartItemsByUser(Long userId) {
        // 透過 DAO 去查該使用者的購物車項目
        return cartItemRepository.findAllByUserId(userId);
    }


	
    @Override
    public List<CartItem> findByCart(Cart cart) {
        return cartItemRepository.findByCart(cart);
    }

    @Override
    public void saveCartItem(Long cartId, CartItem cartItem) {
        Cart cart = cartRepository.findById(cartId); // 這裡回傳 Cart

        if (cart == null) {
            throw new RuntimeException("Cart not found with id: " + cartId);
        }

        cartItem.setCart(cart);
        cartItemRepository.save(cartItem);
    }



	@Override
	public Cart findByCustomerId(Long id) {
		return cartRepository.findByCustomerId(id);
		
	}

	@Override
	public void saveCart(CartItem item) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public CartItem getCartItemById(Long cartItemId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deleteCart(Cart cart) {
		// TODO Auto-generated method stub
		
	}
	@Override
    public Cart getOrCreateCart(Customer customer) {
        Cart cart = cartRepository.findByCustomerId(customer.getId());
        if (cart == null) {
            cart = new Cart();
            cart.setCustomer(customer);
            cartRepository.save(cart);
        }

        // 初始化 CartItem 和 Product
        cart.getItems().forEach(item -> item.getProduct().getPrice());

        return cart;
    }

    @Override
    public void addProductToCart(Customer customer, Long productId, int quantity) {
        Cart cart = getOrCreateCart(customer);
        Product product = productService.getProductById(productId);

        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst().orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemService.saveCartItem(existingItem);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cartItemService.saveCartItem(cartItem);
        }
    }

    @Override
    public void updateCartItemQuantity(Customer customer, Long productId, int quantity) {
        Cart cart = getOrCreateCart(customer);
        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst().orElse(null);
        if (existingItem != null) {
            existingItem.setQuantity(quantity);
            cartItemService.saveCartItem(existingItem);
        }
    }

    @Override
    public void removeProductFromCart(Customer customer, Long productId) {
        Cart cart = getOrCreateCart(customer);
        CartItem itemToRemove = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst().orElse(null);
        if (itemToRemove != null) {
            cart.getItems().remove(itemToRemove);
            cartItemService.deleteCartItem(itemToRemove.getId());
        }
    }

//    @Override
//    public void clearCart(Customer customer) {
//        Cart cart = getOrCreateCart(customer);
//        for (CartItem item : cart.getItems()) {
//            cartItemService.deleteCartItem(item.getId());
//        }
//    }

    @Override
    public List<CartItem> getCartItems(Customer customer) {
        Cart cart = getOrCreateCart(customer);
        return new ArrayList<>(cart.getItems());
    }

	@Override
	public Cart getCartWithProducts(User user) {
		// TODO Auto-generated method stub
		return null;
	}

    @Override
    public void clearCart(Customer customer) {
        if (customer == null) return;
        
        // 取得購物車
        Cart cart = cartRepository.findByCustomerId(customer.getId());
        
        if (cart != null && cart.getItems() != null) {
            // 清空所有商品
            cart.getItems().clear();
            
            // 更新資料庫
            cartRepository.update(cart);
        }
    }

}


   

