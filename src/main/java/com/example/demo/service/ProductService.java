package com.example.demo.service;

import com.example.demo.model.Product;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.ui.Model;

public interface ProductService {
    
    List<Product> getAllProduct();
    
    Product getProductById(Long id);
    
    void saveProduct(Product product);
    
    void updateProduct(Long id, Product updatedProduct);
    
    void deleteProduct(Long id);

	
}
