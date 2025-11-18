package com.example.demo.dao;
import com.example.demo.model.Cart;



import com.example.demo.model.CartItem;
import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import com.example.demo.model.User;
import java.util.List;

public interface CartDAO {
    
    List<Cart> findAll();
    
    Cart findById(Long id);
    
    void save(Cart cart);
    
    void delete(Long id);
 
    void delete(Cart cart);

	Cart findByCustomerId(Long id);
    
	void update(Cart cart);
}


