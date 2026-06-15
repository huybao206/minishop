package com.example.minishop.dto;

import com.example.minishop.model.Product;

public class CartItemDto {

    public Product product;
    public Integer quantity;

    public CartItemDto(Product product, Integer quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Double getSubtotal() {
        return product.getPrice() * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }
}