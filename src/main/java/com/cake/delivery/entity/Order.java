package com.cake.delivery.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne
    @JoinColumn(name = "confectioner_id")
    private User confectioner;

    @ManyToOne
    @JoinColumn(name = "courier_id")
    private User courier;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "desired_date", nullable = false)
    private LocalDate desiredDate;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "delivery_address", nullable = false, columnDefinition = "TEXT")
    private String deliveryAddress;

    @Column(nullable = false)
    private String status;

    private Double weight;

    @Column(columnDefinition = "TEXT")
    private String composition;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<StatusHistory> statusHistories = new ArrayList<>();

    public Order() {}

    public Order(User client, LocalDate desiredDate, String deliveryAddress, Double weight, String composition) {
        this.client = client;
        this.desiredDate = desiredDate;
        this.deliveryAddress = deliveryAddress;
        this.weight = weight;
        this.composition = composition;
        this.orderDate = LocalDateTime.now();
        this.status = "NEW";
        this.totalAmount = 0.0;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getClient() { return client; }
    public void setClient(User client) { this.client = client; }

    public User getConfectioner() { return confectioner; }
    public void setConfectioner(User confectioner) { this.confectioner = confectioner; }

    public User getCourier() { return courier; }
    public void setCourier(User courier) { this.courier = courier; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public LocalDate getDesiredDate() { return desiredDate; }
    public void setDesiredDate(LocalDate desiredDate) { this.desiredDate = desiredDate; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public String getComposition() { return composition; }
    public void setComposition(String composition) { this.composition = composition; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }

    public List<StatusHistory> getStatusHistories() { return statusHistories; }
    public void setStatusHistories(List<StatusHistory> statusHistories) { this.statusHistories = statusHistories; }

    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
}