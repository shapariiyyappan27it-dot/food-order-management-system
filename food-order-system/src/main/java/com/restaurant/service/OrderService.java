package com.restaurant.service;

import com.restaurant.dto.OrderDTO;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.repository.MenuItemRepository;
import com.restaurant.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private MenuItemRepository menuItemRepository;
    
    // Get all orders
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Get order by ID
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return convertToDTO(order);
    }
    
    // Create order
    public OrderDTO createOrder(OrderDTO orderDTO) {
        if (orderDTO.getOrderItems() == null || orderDTO.getOrderItems().isEmpty()) {
            throw new ValidationException("Order must have at least one item");
        }
        
        Order order = new Order();
        order.setCustomerName(orderDTO.getCustomerName());
        
        // Add order items
        for (OrderDTO.OrderItemDTO itemDTO : orderDTO.getOrderItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemDTO.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemDTO.getMenuItemId()));
            
            if (!menuItem.getAvailability()) {
                throw new ValidationException("Menu item " + menuItem.getItemName() + " is not available");
            }
            
            OrderItem orderItem = new OrderItem(order, menuItem, itemDTO.getQuantity());
            order.getOrderItems().add(orderItem);
        }
        
        // Calculate total
        order.calculateTotal();
        
        Order savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }
    
    // Update order status
    public OrderDTO updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        // Validate status
        if (!isValidOrderStatus(status)) {
            throw new ValidationException("Invalid order status. Must be Placed, Preparing, or Delivered");
        }
        
        order.setOrderStatus(status);
        Order updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }
    
    // Delete order
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }
    
    // Get orders by status
    public List<OrderDTO> getOrdersByStatus(String status) {
        return orderRepository.findByOrderStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Validate order status
    private boolean isValidOrderStatus(String status) {
        return status != null && 
               (status.equals("Placed") || status.equals("Preparing") || status.equals("Delivered"));
    }
    
    // Convert Entity to DTO
    private OrderDTO convertToDTO(Order order) {
        List<OrderDTO.OrderItemDTO> orderItemDTOs = order.getOrderItems().stream()
                .map(item -> new OrderDTO.OrderItemDTO(
                        item.getMenuItem().getId(),
                        item.getMenuItem().getItemName(),
                        item.getQuantity(),
                        item.getMenuItem().getPrice(),
                        item.getSubtotal()
                ))
                .collect(Collectors.toList());
        
        return new OrderDTO(
                order.getId(),
                order.getCustomerName(),
                orderItemDTOs,
                order.getTotalAmount(),
                order.getOrderStatus(),
                order.getOrderDate()
        );
    }
}

