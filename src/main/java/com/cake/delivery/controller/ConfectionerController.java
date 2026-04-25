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
@RequestMapping("/confectioner")
public class ConfectionerController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StatusHistoryRepository statusHistoryRepository;

    // Главная страница кондитера - список заказов
    @GetMapping("/orders")
    public String showOrders(Model model) {
        // Показываем заказы со статусами NEW и IN_PROGRESS
        List<Order> newOrders = orderRepository.findByStatusOrderByIdAsc("NEW");
        List<Order> inProgressOrders = orderRepository.findByStatusOrderByIdAsc("IN_PROGRESS");

        model.addAttribute("newOrders", newOrders);
        model.addAttribute("inProgressOrders", inProgressOrders);

        return "confectioner/orders";
    }

    // Начать готовку
    @PostMapping("/start/{orderId}")
    public String startCooking(@PathVariable Long orderId,
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Заказ не найден"));

            // Проверяем, что заказ в статусе NEW
            if (!"NEW".equals(order.getStatus())) {
                redirectAttributes.addFlashAttribute("error", "Заказ уже взят в работу или готов");
                return "redirect:/confectioner/orders";
            }

            // Получаем текущего кондитера
            String email = auth.getName();
            User confectioner = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Кондитер не найден"));

            // Обновляем статус заказа
            order.setStatus("IN_PROGRESS");
            order.setConfectioner(confectioner);
            orderRepository.save(order);

            // Сохраняем историю статуса
            StatusHistory history = new StatusHistory(order, confectioner, "IN_PROGRESS");
            statusHistoryRepository.save(history);

            redirectAttributes.addFlashAttribute("message", "✅ Заказ №" + orderId + " взят в работу");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка: " + e.getMessage());
        }

        return "redirect:/confectioner/orders";
    }

    // Завершить готовку
    @PostMapping("/complete/{orderId}")
    public String completeCooking(@PathVariable Long orderId,
                                  Authentication auth,
                                  RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Заказ не найден"));

            // Проверяем, что заказ в статусе IN_PROGRESS
            if (!"IN_PROGRESS".equals(order.getStatus())) {
                redirectAttributes.addFlashAttribute("error", "Заказ не в работе");
                return "redirect:/confectioner/orders";
            }

            // Получаем текущего кондитера
            String email = auth.getName();
            User confectioner = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Кондитер не найден"));

            // Обновляем статус заказа
            order.setStatus("READY");
            orderRepository.save(order);

            // Сохраняем историю статуса
            StatusHistory history = new StatusHistory(order, confectioner, "READY");
            statusHistoryRepository.save(history);

            redirectAttributes.addFlashAttribute("message", "✅ Заказ №" + orderId + " готов! Передан курьеру");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Ошибка: " + e.getMessage());
        }

        return "redirect:/confectioner/orders";
    }
}