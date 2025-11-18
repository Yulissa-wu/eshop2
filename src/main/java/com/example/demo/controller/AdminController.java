package com.example.demo.controller;

import java.math.BigDecimal;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Product;
import com.example.demo.model.ProductImage;
import com.example.demo.model.User;
import com.example.demo.service.ProductService;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private ProductService productService;

	@GetMapping("/dashboard")
	public String adminDashboard(HttpSession session, Model model) {
		User user = (User) session.getAttribute("currentUser");
		if (user == null || !"ADMIN".equals(user.getRole())) {
			return "redirect:/auth/login";
		}

		model.addAttribute("products", productService.getAllProduct());
		model.addAttribute("currentUser", user);
		return "admin-dashboard"; // 管理頁面
	}

	@GetMapping("/add-product")
	public String showAddProductForm(HttpSession session, Model model) {
		User user = (User) session.getAttribute("currentUser");
		if (user == null || !"ADMIN".equals(user.getRole())) {
			return "redirect:/auth/login";
		}
		

		model.addAttribute("product", new Product());
		return "add-product";
	}

	// 儲存商品
	@PostMapping("/save-product")
	public String saveProduct(@ModelAttribute Product product,
                              HttpSession session) {
	    User user = (User) session.getAttribute("currentUser");
	    if (user == null || !"ADMIN".equals(user.getRole())) {
	        return "redirect:/auth/login";
	    }

	    // 如果 images 為 null，就初始化
	    if (product.getImages() == null) {
	        product.setImages(new ProductImage());
	    }

//	    product.getImages().setImageUrl(imageUrl != null ? imageUrl : "");
//	    product.getImages().setProduct(product);

	    // 確保非 null 欄位
	    if (product.getName() == null) product.setName("預設商品名稱");
	    if (product.getDescription() == null) product.setDescription("預設敘述");
	    if (product.getPrice() == null) product.setPrice(BigDecimal.ZERO);
	    if (product.getStock() == null) product.setStock(0);

	    productService.saveProduct(product);
	    return "redirect:/admin/dashboard";
	}

		// 不使用 Category，直接存
//        productService.saveProduct(product);
//        return "redirect:/admin/dashboard";
//	}

	@GetMapping("/edit-product/{id}")
	public String showEditProductForm(@PathVariable Long id, HttpSession session, Model model) {
		User user = (User) session.getAttribute("currentUser");
		if (user == null || !"ADMIN".equals(user.getRole())) {
			return "redirect:/auth/login";
		}
	    Product product = productService.getProductById(id);

//	    // 如果 images 為 null，才初始化
//	    if (product.getImages() == null) {
//	        ProductImage image = new ProductImage();
//	        image.setProduct(product);
//	        product.setImages(image);
//	    }

	    model.addAttribute("product", product);
	    	return "edit-product";
	}

	@PostMapping("/update-product/{id}")
	public String updateProduct(@PathVariable Long id, @ModelAttribute Product product, HttpSession session) {
		User user = (User) session.getAttribute("currentUser");
		if (user == null || !"ADMIN".equals(user.getRole())) {
			return "redirect:/auth/login";
		}

		productService.updateProduct(id, product);
		return "redirect:/admin/dashboard";
	}

	@GetMapping("/delete-product/{id}")
	public String deleteProduct(@PathVariable Long id, HttpSession session) {
		User user = (User) session.getAttribute("currentUser");
		if (user == null || !"ADMIN".equals(user.getRole())) {
			return "redirect:/auth/login";
		}

		productService.deleteProduct(id);
		return "redirect:/admin/dashboard";
	}
}
