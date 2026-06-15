package com.example.minishop.controller;

import com.example.minishop.dto.CartItemDto;
import com.example.minishop.model.OrderEntity;
import com.example.minishop.model.OrderItem;
import com.example.minishop.model.Product;
import com.example.minishop.repository.OrderRepository;
import com.example.minishop.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class CartController {

    public static final String CART_SESSION_KEY = "CART";

    public final ProductRepository productRepository;
    public final OrderRepository orderRepository;

    public CartController(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @SuppressWarnings("unchecked")
    public Map<Long, Integer> getCart(HttpSession session) {
        Object cartObject = session.getAttribute(CART_SESSION_KEY);

        if (cartObject == null) {
            Map<Long, Integer> cart = new HashMap<>();
            session.setAttribute(CART_SESSION_KEY, cart);
            return cart;
        }

        return (Map<Long, Integer>) cartObject;
    }

    public List<CartItemDto> buildCartItems(Map<Long, Integer> cart) {
        List<CartItemDto> items = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Long productId = entry.getKey();
            Integer quantity = entry.getValue();

            Product product = productRepository.findById(productId).orElse(null);

            if (product != null) {
                items.add(new CartItemDto(product, quantity));
            }
        }

        return items;
    }

    public Double calculateTotal(List<CartItemDto> items) {
        double total = 0;

        for (CartItemDto item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            HttpSession session) {

        if (quantity < 1) {
            quantity = 1;
        }

        Product product = productRepository.findById(productId).orElse(null);

        if (product == null) {
            return "redirect:/";
        }

        Map<Long, Integer> cart = getCart(session);

        Integer currentQuantity = cart.getOrDefault(productId, 0);
        cart.put(productId, currentQuantity + quantity);

        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        Map<Long, Integer> cart = getCart(session);
        List<CartItemDto> items = buildCartItems(cart);

        model.addAttribute("items", items);
        model.addAttribute("total", calculateTotal(items));

        return "cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long productId,
                             @RequestParam Integer quantity,
                             HttpSession session) {

        Map<Long, Integer> cart = getCart(session);

        if (quantity <= 0) {
            cart.remove(productId);
        } else {
            cart.put(productId, quantity);
        }

        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId,
                                 HttpSession session) {

        Map<Long, Integer> cart = getCart(session);
        cart.remove(productId);

        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        Map<Long, Integer> cart = getCart(session);
        List<CartItemDto> items = buildCartItems(cart);

        if (items.isEmpty()) {
            return "redirect:/cart";
        }

        model.addAttribute("items", items);
        model.addAttribute("total", calculateTotal(items));

        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@RequestParam String customerName,
                             @RequestParam String phone,
                             @RequestParam String address,
                             HttpSession session,
                             Model model) {

        Map<Long, Integer> cart = getCart(session);
        List<CartItemDto> cartItems = buildCartItems(cart);

        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }


        for (CartItemDto cartItem : cartItems) {
            Product product = cartItem.getProduct();
            Integer quantity = cartItem.getQuantity();

            Integer currentStock = product.getStock() == null ? 0 : product.getStock();

            if (quantity > currentStock) {
                model.addAttribute("items", cartItems);
                model.addAttribute("total", calculateTotal(cartItems));
                model.addAttribute("error",
                        "Sản phẩm '" + product.getName() + "' chỉ còn " + currentStock + " sản phẩm trong kho.");

                return "cart";
            }
        }

        OrderEntity order = new OrderEntity();
        order.setCustomerName(customerName);
        order.setPhone(phone);
        order.setAddress(address);
        order.setStatus("PENDING");

        double total = 0;

        for (CartItemDto cartItem : cartItems) {
            Product product = cartItem.getProduct();
            Integer quantity = cartItem.getQuantity();

            OrderItem orderItem = new OrderItem(product, quantity, product.getPrice());
            order.addItem(orderItem);

            total += orderItem.getSubtotal();


            Integer currentStock = product.getStock() == null ? 0 : product.getStock();
            product.setStock(currentStock - quantity);
            productRepository.save(product);
        }

        order.setTotalAmount(total);

        OrderEntity savedOrder = orderRepository.save(order);


        session.removeAttribute(CART_SESSION_KEY);

        model.addAttribute("order", savedOrder);

        return "success";
    }
}