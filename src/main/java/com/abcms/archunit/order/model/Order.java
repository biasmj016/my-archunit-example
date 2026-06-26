package com.abcms.archunit.order.model;

public class Order {

    private final Long id;
    private final Long userId;
    private final String product;
    private final int quantity;

    public Order(Long id, Long userId, String product, int quantity) {
        this.id = id;
        this.userId = userId;
        this.product = product;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}
