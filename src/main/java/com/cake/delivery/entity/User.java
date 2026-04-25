package com.cake.delivery.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String phone;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String role; // CLIENT, CONFECTIONER, COURIER, OWNER

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Связи
    @OneToMany(mappedBy = "client")
    private List<Order> clientOrders = new ArrayList<>();

    @OneToMany(mappedBy = "confectioner")
    private List<Order> confectionerOrders = new ArrayList<>();

    @OneToMany(mappedBy = "courier")
    private List<Order> courierOrders = new ArrayList<>();

    @OneToMany(mappedBy = "changedBy")
    private List<StatusHistory> statusHistories = new ArrayList<>();

    // Конструкторы
    public User() {}

    public User(String name, String phone, String email, String passwordHash, String role) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<Order> getClientOrders() { return clientOrders; }
    public void setClientOrders(List<Order> clientOrders) { this.clientOrders = clientOrders; }

    public List<Order> getConfectionerOrders() { return confectionerOrders; }
    public void setConfectionerOrders(List<Order> confectionerOrders) { this.confectionerOrders = confectionerOrders; }

    public List<Order> getCourierOrders() { return courierOrders; }
    public void setCourierOrders(List<Order> courierOrders) { this.courierOrders = courierOrders; }

    public List<StatusHistory> getStatusHistories() { return statusHistories; }
    public void setStatusHistories(List<StatusHistory> statusHistories) { this.statusHistories = statusHistories; }
}