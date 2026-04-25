package com.cake.delivery.controller;

import com.cake.delivery.dto.OrderRequest;
import com.cake.delivery.entity.Order;
import com.cake.delivery.entity.OrderItem;
import com.cake.delivery.entity.Product;
import com.cake.delivery.entity.User;
import com.cake.delivery.repository.OrderItemRepository;
import com.cake.delivery.repository.OrderRepository;
import com.cake.delivery.repository.ProductRepository;
import com.cake.delivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/create/{productId}")
    public String showOrderForm(@PathVariable Long productId, Model model, Authentication auth) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Торт не найден"));

        model.addAttribute("product", product);
        model.addAttribute("orderRequest", new OrderRequest());
        model.addAttribute("today", LocalDate.now());

        return "order-form";
    }

    @PostMapping("/create")
    public String createOrder(@ModelAttribute OrderRequest orderRequest,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        try {
            // Валидация комментария
            if (orderRequest.getComment() != null && orderRequest.getComment().length() > 50) {
                redirectAttributes.addFlashAttribute("error", "❌ Комментарий не должен превышать 50 символов");
                return "redirect:/order/create/" + orderRequest.getProductId();
            }

            String email = auth.getName();
            User client = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            Product product = productRepository.findById(orderRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Торт не найден"));

            Order order = new Order();
            order.setClient(client);
            order.setDesiredDate(orderRequest.getDesiredDate());
            order.setDeliveryAddress(orderRequest.getDeliveryAddress());
            order.setComment(orderRequest.getComment());
            order.setWeight(product.getWeight());
            order.setComposition(product.getComposition());
            order.setProductName(product.getName());
            order.setStatus("NEW");
            order.setTotalAmount(product.getPrice());
            order.setOrderDate(LocalDate.now().atStartOfDay());

            Order savedOrder = orderRepository.save(order);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setQuantity(1);
            orderItem.setPricePerUnit(product.getPrice());

            orderItemRepository.save(orderItem);

            redirectAttributes.addFlashAttribute("message", "✅ Ваш заказ успешно создан и передан в работу!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка при создании заказа: " + e.getMessage());
        }

        return "redirect:/order/create/" + orderRequest.getProductId();
    }
}