package com.example.demo.service.impl;

import com.example.demo.dao.ProductDAO;
import com.example.demo.model.Order;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.service.OrderService;
import com.example.demo.service.ProductService;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import javax.servlet.http.HttpSession;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductDAO productRepository;
    @Autowired
    private OrderService orderService;
    @Autowired
    private SessionFactory sessionFactory;
    

    
    @Override
    public List<Product> getAllProduct() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    @Override
    public void updateProduct(Long id, Product updatedProduct) {
        Product existingProduct = productRepository.findById(id);
        if (existingProduct != null) {
            existingProduct.setId(updatedProduct.getId());
            existingProduct.setPrice(updatedProduct.getPrice());
            existingProduct.setImages(updatedProduct.getImages());
            existingProduct.setName(updatedProduct.getName());
            productRepository.save(existingProduct);
        }
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.delete(id);
    }
    
//    @Override
//    public String listProduct4(@RequestParam(defaultValue = "1") int page,HttpSession session, Model model) {
//        // 取得 session 中的使用者
//    User user = (User) session.getAttribute("currentUser");
//    if (user == null || user.getCustomer() == null) {
//		return "redirect:/auth/login";
//	}
//    
//    Long customerId = user.getCustomer().getId();
//	List<Order> orders = orderService.findByCustomerId(customerId);
//	int pageSize = 16;
//	int offset = (page - 1) * pageSize;
//
//	String sql = "FROM Order o WHERE o.customer.id = :cid ORDER BY o.createdAt DESC";
//
//	List<Order> pageorders = sessionFactory.getCurrentSession().createQuery(sql, Order.class)
//			.setParameter("cid", customerId).setFirstResult(offset).setMaxResults(pageSize).list();
//
//	long totalCount = sessionFactory.getCurrentSession()
//			.createQuery("SELECT COUNT(o) FROM Order o WHERE o.customer.id = :cid", Long.class)
//			.setParameter("cid", customerId).uniqueResult();
//
//	int totalPages = (int) Math.ceil((double) totalCount / pageSize);
//
//	model.addAttribute("pageorders", pageorders);
//	model.addAttribute("currentPage", page);
//	model.addAttribute("totalPages", totalPages);
//	return sql;
//	
//    }
}



