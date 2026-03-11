package com.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDTO {
    
    private Long id;
    
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    @NotEmpty(message = "Order must have at least one item")
    private List<OrderItemDTO> orderItems;
    
    private BigDecimal totalAmount;
    private String orderStatus;
    private LocalDateTime orderDate;
    
    // Constructors
    public OrderDTO() {
    }
    
    public OrderDTO(Long id, String customerName, List<OrderItemDTO> orderItems,
                   BigDecimal totalAmount, String orderStatus, LocalDateTime orderDate) {
        this.id = id;
        this.customerName = customerName;
        this.orderItems = orderItems;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.orderDate = orderDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getOrderStatus() {
        return orderStatus;
    }
    
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    // Inner class for OrderItem DTO
    public static class OrderItemDTO {
        private Long menuItemId;
        private String itemName;
        private int quantity;
        private BigDecimal price;
        private BigDecimal subtotal;
        
        public OrderItemDTO() {
        }
        
        public OrderItemDTO(Long menuItemId, String itemName, int quantity, 
                          BigDecimal price, BigDecimal subtotal) {
            this.menuItemId = menuItemId;
            this.itemName = itemName;
            this.quantity = quantity;
            this.price = price;
            this.subtotal = subtotal;
        }
        
        // Getters and Setters
        public Long getMenuItemId() {
            return menuItemId;
        }
        
        public void setMenuItemId(Long menuItemId) {
            this.menuItemId = menuItemId;
        }
        
        public String getItemName() {
            return itemName;
        }
        
        public void setItemName(String itemName) {
            this.itemName = itemName;
        }
        
        public int getQuantity() {
            return quantity;
        }
        
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
        
        public BigDecimal getPrice() {
            return price;
        }
        
        public void setPrice(BigDecimal price) {
            this.price = price;
        }
        
        public BigDecimal getSubtotal() {
            return subtotal;
        }
        
        public void setSubtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
        }
    }
}

