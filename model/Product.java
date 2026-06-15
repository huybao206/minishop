package com.example.minishop.model;

 import jakarta.persistence.*;

 @Entity
 @Table(name = "products")
public class Product {
     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     public Long id;

     public String name;
     public String category;
     public Double price;
     public  String size;
     public  String color;
     public Integer stock;

     @Column(length = 1000)
     public  String description;
     @Column(name = "image_url", length = 1000)
     public String imageUrl;

     public Product() {
     }

     public Product(String name, String category, Double price, String size, String color,
                    Integer stock, String description, String imageUrl) {
         this.name = name;
         this.category = category;
         this.price = price;
         this.size = size;
         this.color = color;
         this.stock = stock;
         this.description = description;
         this.imageUrl = imageUrl;
     }

     public Long getId() {
         return id;
     }

     public String getName() {
         return name;
     }

     public String getCategory() {
         return category;
     }

     public Double getPrice() {
         return price;
     }

     public String getSize() {
         return size;
     }

     public String getColor() {
         return color;
     }

     public Integer getStock() {
         return stock;
     }

     public String getDescription() {
         return description;
     }

     public String getImageUrl() {
         return imageUrl;
     }

     public void setId(Long id) {
         this.id = id;
     }

     public void setName(String name) {
         this.name = name;
     }

     public void setCategory(String category) {
         this.category = category;
     }

     public void setPrice(Double price) {
         this.price = price;
     }

     public void setSize(String size) {
         this.size = size;
     }

     public void setColor(String color) {
         this.color = color;
     }

     public void setStock(Integer stock) {
         this.stock = stock;
     }

     public void setDescription(String description) {
         this.description = description;
     }

     public void setImageUrl(String imageUrl) {
         this.imageUrl = imageUrl;
     }
 }


