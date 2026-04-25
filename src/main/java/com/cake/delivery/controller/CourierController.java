package com.cake.delivery.controller;

import com.cake.delivery.entity.Order;
import com.cake.delivery.entity.StatusHistory;
import com.cake.delivery.entity.User;
import com.cake.delivery.repository.OrderRepository;
import com.cake.delivery.repository.StatusHistoryRepository;
import com.cake.delivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/courier")
public class CourierController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StatusHistoryRepository statusHistoryRepository;

    @GetMapping("/orders")
    public String showOrders(Model model) {
        List<Order> readyOrders = orderRepository.findByStatusOrderByIdAsc("READY");
        List<Order> deliveringOrders = orderRepository.findByStatusOrderByIdAsc("DELIVERING");

        model.addAttribute("readyOrders", readyOrders);
        model.addAttribute("deliveringOrders", deliveringOrders);

        return "courier/orders";
    }

    @PostMapping("/take/{orderId}")
    public String takeDelivery(@PathVariable Long orderId,
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Заказ не найден"));

            if (!"READY".equals(order.getStatus())) {
                redirectAttributes.addFlashAttribute("error", "Заказ не готов к доставке");
                return "redirect:/courier/orders";
            }

            String email = auth.getName();
            User courier = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Курьер не найден"));

            order.setStatus("DELIVERING");
            order.setCourier(courier);
            orderRepository.save(order);

            StatusHistory history = new StatusHistory(order, courier, "DELIVERING");
            statusHistoryRepository.save(history);

            redirectAttributes.addFlashAttribute("message", "✅ Заказ №" + orderId + " взят в доставку");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка: " + e.getMessage());
        }

        return "redirect:/courier/orders";
    }

    @PostMapping("/deliver/{orderId}")
    public String deliverOrder(@PathVariable Long orderId,
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Заказ не найден"));

            if (!"DELIVERING".equals(order.getStatus())) {
                redirectAttributes.addFlashAttribute("error", "Заказ не в доставке");
                return "redirect:/courier/orders";
            }

            String email = auth.getName();
            User courier = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Курьер не найден"));

            order.setStatus("COMPLETED");
            orderRepository.save(order);

            StatusHistory history = new StatusHistory(order, courier, "COMPLETED");
            statusHistoryRepository.save(history);

            redirectAttributes.addFlashAttribute("message", "✅ Заказ №" + orderId + " доставлен клиенту!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка: " + e.getMessage());
        }

        return "redirect:/courier/orders";
    }

    @GetMapping("/cancel/{orderId}")
    public String showCancelForm(@PathVariable Long orderId, Model model) {
        model.addAttribute("orderId", orderId);
        return "courier/cancel-form";
    }

    @PostMapping("/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId,
                              @RequestParam String reason,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        try {
            // Валидация причины отмены
            if (reason != null && reason.length() > 50) {
                redirectAttributes.addFlashAttribute("error", "❌ Причина отмены не должна превышать 50 символов");
                return "redirect:/courier/orders";
            }

            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Заказ не найден"));

            if (!"DELIVERING".equals(order.getStatus()) && !"READY".equals(order.getStatus())) {
                redirectAttributes.addFlashAttribute("error", "Заказ нельзя отменить");
                return "redirect:/courier/orders";
            }

            String email = auth.getName();
            User courier = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Курьер не найден"));

            order.setStatus("CANCELLED");
            order.setCancelReason(reason);
            orderRepository.save(order);

            StatusHistory history = new StatusHistory(order, courier, "CANCELLED");
            statusHistoryRepository.save(history);

            redirectAttributes.addFlashAttribute("message", "❌ Заказ №" + orderId + " отменён. Причина: " + reason);

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка: " + e.getMessage());
        }

        return "redirect:/courier/orders";
    }
}