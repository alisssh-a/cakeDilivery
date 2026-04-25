package com.cake.delivery.dto;

import java.time.LocalDate;

public class OrderRequest {

    private Long productId;
    private String deliveryAddress;
    private LocalDate desiredDate;
    private String comment;

    // Конструкторы
    public OrderRequest() {}

    public OrderRequest(Long productId, String deliveryAddress, LocalDate desiredDate, String comment) {
        this.productId = productId;
        this.deliveryAddress = deliveryAddress;
        this.desiredDate = desiredDate;
        this.comment = comment;
    }

    // Геттеры и сеттеры
    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public LocalDate getDesiredDate() {
        return desiredDate;
    }

    public void setDesiredDate(LocalDate desiredDate) {
        this.desiredDate = desiredDate;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}