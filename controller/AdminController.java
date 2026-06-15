package com.example.minishop.controller;

import com.example.minishop.model.OrderEntity;
import com.example.minishop.model.Product;
import com.example.minishop.repository.OrderRepository;
import com.example.minishop.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    public static final String ADMIN_SESSION_KEY = "ADMIN_LOGIN";

    @Value("${app.admin.username}")
    public String adminUsername;

    @Value("${app.admin.password}")
    public String adminPassword;

    public final ProductRepository productRepository;
    public final OrderRepository orderRepository;

    public AdminController(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public boolean isAdminLoggedIn(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION_KEY));
    }

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {

        if (adminUsername.equals(username) && adminPassword.equals(password)) {
            session.setAttribute(ADMIN_SESSION_KEY, true);
            return "redirect:/admin/dashboard";
        }

        redirectAttributes.addFlashAttribute("error", "Sai tài khoản hoặc mật khẩu");
        return "redirect:/admin/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(ADMIN_SESSION_KEY);
        return "redirect:/admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();

        double revenue = 0;

        for (OrderEntity order : orderRepository.findAll()) {
            if (order.getTotalAmount() != null) {
                revenue += order.getTotalAmount();
            }
        }

        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("revenue", revenue);

        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String products(HttpSession session, Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        model.addAttribute("products", products);

        return "admin/products";
    }

    @GetMapping("/products/add")
    public String addProductPage(HttpSession session, Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        model.addAttribute("product", new Product());
        return "admin/product-form";
    }

    @GetMapping("/products/edit/{id}")
    public String editProductPage(@PathVariable Long id,
                                  HttpSession session,
                                  Model model) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return "redirect:/admin/products";
        }

        model.addAttribute("product", product);
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product,
                              HttpSession session) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        productRepository.save(product);
        return "redirect:/admin/products";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        try {
            productRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Xóa sản phẩm thành công");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa sản phẩm này vì đã có trong đơn hàng"
            );
        }

        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        model.addAttribute("orders", orderRepository.findAllByOrderByCreatedAtDesc());
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id,
                              HttpSession session,
                              Model model) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        OrderEntity order = orderRepository.findOrderDetailById(id).orElse(null);

        if (order == null) {
            return "redirect:/admin/orders";
        }

        model.addAttribute("order", order);
        return "admin/order-detail";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    HttpSession session) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        OrderEntity order = orderRepository.findById(id).orElse(null);

        if (order != null) {
            order.setStatus(status);
            orderRepository.save(order);
        }

        return "redirect:/admin/orders";
    }
}