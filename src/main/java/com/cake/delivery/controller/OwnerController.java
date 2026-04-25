package com.cake.delivery.controller;

import com.cake.delivery.entity.Order;
import com.cake.delivery.entity.User;
import com.cake.delivery.repository.OrderRepository;
import com.cake.delivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/owner")
public class OwnerController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Order> allOrders = orderRepository.findAll();

        long completedOrders = allOrders.stream()
                .filter(o -> "COMPLETED".equals(o.getStatus()))
                .count();

        long todayOrders = allOrders.stream()
                .filter(o -> o.getOrderDate().isAfter(LocalDate.now().atStartOfDay()))
                .count();

        double totalRevenue = allOrders.stream()
                .filter(o -> "COMPLETED".equals(o.getStatus()))
                .mapToDouble(Order::getTotalAmount)
                .sum();

        List<User> allUsers = userRepository.findAll();
        List<User> confectioners = allUsers.stream()
                .filter(u -> "CONFECTIONER".equals(u.getRole()))
                .collect(Collectors.toList());
        List<User> couriers = allUsers.stream()
                .filter(u -> "COURIER".equals(u.getRole()))
                .collect(Collectors.toList());

        List<String> cakeNames = allOrders.stream()
                .map(Order::getProductName)
                .filter(n -> n != null && !n.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute("todayOrders", todayOrders);
        model.addAttribute("completedOrders", completedOrders);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("confectioners", confectioners);
        model.addAttribute("couriers", couriers);
        model.addAttribute("cakeNames", cakeNames);
        model.addAttribute("filteredOrders", allOrders);

        return "owner/dashboard";
    }

    @GetMapping("/filter")
    public String filterOrders(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String employee,
            @RequestParam(required = false) String cakeName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean reset,
            Model model) {

        List<Order> allOrders = orderRepository.findAll();
        List<Order> filteredOrders = allOrders;

        if (reset != null && reset) {
            model.addAttribute("filteredOrders", allOrders);
            return "owner/dashboard :: results";
        }

        // Фильтр по периоду
        if (period != null || (startDate != null && endDate != null)) {
            LocalDateTime start = null;
            LocalDateTime end = LocalDateTime.now();

            if ("week".equals(period)) {
                start = LocalDate.now().minusWeeks(1).atStartOfDay();
            } else if ("month".equals(period)) {
                start = LocalDate.now().minusMonths(1).atStartOfDay();
            } else if (startDate != null && endDate != null && !startDate.isEmpty() && !endDate.isEmpty()) {
                start = LocalDate.parse(startDate).atStartOfDay();
                end = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
            }

            if (start != null) {
                final LocalDateTime finalStart = start;
                final LocalDateTime finalEnd = end;
                filteredOrders = filteredOrders.stream()
                        .filter(o -> o.getOrderDate().isAfter(finalStart) && o.getOrderDate().isBefore(finalEnd))
                        .collect(Collectors.toList());
            }
        }

        // Фильтр по сотруднику
        if (employee != null && !employee.isEmpty()) {
            String[] parts = employee.split("_");
            if (parts.length == 2) {
                String role = parts[0];
                Long empId = Long.parseLong(parts[1]);

                if ("confectioner".equals(role)) {
                    filteredOrders = filteredOrders.stream()
                            .filter(o -> o.getConfectioner() != null && empId.equals(o.getConfectioner().getId()))
                            .collect(Collectors.toList());
                } else if ("courier".equals(role)) {
                    filteredOrders = filteredOrders.stream()
                            .filter(o -> o.getCourier() != null && empId.equals(o.getCourier().getId()))
                            .collect(Collectors.toList());
                }
            }
        }

        // Фильтр по торту
        if (cakeName != null && !cakeName.isEmpty()) {
            filteredOrders = filteredOrders.stream()
                    .filter(o -> cakeName.equals(o.getProductName()))
                    .collect(Collectors.toList());
        }

        // Фильтр по статусу
        if (status != null && !status.isEmpty()) {
            filteredOrders = filteredOrders.stream()
                    .filter(o -> status.equals(o.getStatus()))
                    .collect(Collectors.toList());
        }

        model.addAttribute("filteredOrders", filteredOrders);
        return "owner/dashboard :: results";
    }
    @GetMapping("/orders-table")
    public String getOrdersTable(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String employee,
            @RequestParam(required = false) String cakeName,
            @RequestParam(required = false) String status,
            Model model) {

        List<Order> allOrders = orderRepository.findAll();
        List<Order> filteredOrders = allOrders;

        // Фильтр по периоду
        if (period != null || (startDate != null && endDate != null)) {
            LocalDateTime start = null;
            LocalDateTime end = LocalDateTime.now();

            if ("week".equals(period)) {
                start = LocalDate.now().minusWeeks(1).atStartOfDay();
            } else if ("month".equals(period)) {
                start = LocalDate.now().minusMonths(1).atStartOfDay();
            } else if (startDate != null && endDate != null && !startDate.isEmpty() && !endDate.isEmpty()) {
                start = LocalDate.parse(startDate).atStartOfDay();
                end = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
            }

            if (start != null) {
                final LocalDateTime finalStart = start;
                final LocalDateTime finalEnd = end;
                filteredOrders = filteredOrders.stream()
                        .filter(o -> o.getOrderDate().isAfter(finalStart) && o.getOrderDate().isBefore(finalEnd))
                        .collect(Collectors.toList());
            }
        }

        // Фильтр по сотруднику
        if (employee != null && !employee.isEmpty()) {
            String[] parts = employee.split("_");
            if (parts.length == 2) {
                String role = parts[0];
                Long empId = Long.parseLong(parts[1]);
                if ("confectioner".equals(role)) {
                    filteredOrders = filteredOrders.stream()
                            .filter(o -> o.getConfectioner() != null && empId.equals(o.getConfectioner().getId()))
                            .collect(Collectors.toList());
                } else if ("courier".equals(role)) {
                    filteredOrders = filteredOrders.stream()
                            .filter(o -> o.getCourier() != null && empId.equals(o.getCourier().getId()))
                            .collect(Collectors.toList());
                }
            }
        }

        // Фильтр по торту
        if (cakeName != null && !cakeName.isEmpty()) {
            filteredOrders = filteredOrders.stream()
                    .filter(o -> cakeName.equals(o.getProductName()))
                    .collect(Collectors.toList());
        }

        // Фильтр по статусу
        if (status != null && !status.isEmpty()) {
            filteredOrders = filteredOrders.stream()
                    .filter(o -> status.equals(o.getStatus()))
                    .collect(Collectors.toList());
        }

        model.addAttribute("filteredOrders", filteredOrders);
        return "owner/orders-table"; // отдельный шаблон только для таблицы
    }
}