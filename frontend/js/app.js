// Food Order Management System - JavaScript

const API_BASE_URL = 'http://localhost:8080/api';

// Store for selected menu items in order
let selectedOrderItems = {};

// ==================== INITIALIZATION ====================

document.addEventListener('DOMContentLoaded', function() {
    loadMenuItems();
    loadOrders();
});

// ==================== NAVIGATION ====================

function showSection(section) {
    if (section === 'menu') {
        document.getElementById('menu-section').style.display = 'block';
        document.getElementById('orders-section').style.display = 'none';
        loadMenuItems();
    } else if (section === 'orders') {
        document.getElementById('menu-section').style.display = 'none';
        document.getElementById('orders-section').style.display = 'block';
        loadOrders();
    }
    
    // Update nav active state
    document.querySelectorAll('.nav-link').forEach(link => {
        link.classList.remove('active');
    });
    event.target.classList.add('active');
}

// ==================== MENU ITEMS ====================

async function loadMenuItems() {
    try {
        const response = await fetch(`${API_BASE_URL}/menuitems`);
        if (!response.ok) throw new Error('Failed to fetch menu items');
        
        const menuItems = await response.json();
        renderMenuItems(menuItems);
    } catch (error) {
        showAlert('menuAlert', 'Error loading menu items: ' + error.message, 'danger');
    }
}

function renderMenuItems(menuItems) {
    const tbody = document.getElementById('menuTableBody');
    
    if (menuItems.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center py-4">
                    <div class="empty-state">
                        <i class="fas fa-utensils"></i>
                        <h4>No Menu Items</h4>
                        <p>Add some menu items to get started</p>
                    </div>
                </td>
            </tr>
        `;
        return;
    }
    
    tbody.innerHTML = menuItems.map(item => `
        <tr class="fade-in">
            <td>${item.id}</td>
            <td><strong>${item.itemName}</strong></td>
            <td><span class="badge badge-${item.category.toLowerCase().replace('-', '')}">${item.category}</span></td>
            <td>$${parseFloat(item.price).toFixed(2)}</td>
            <td>
                <span class="badge badge-${item.availability ? 'available' : 'unavailable'}">
                    ${item.availability ? 'Available' : 'Unavailable'}
                </span>
            </td>
            <td>${formatDate(item.createdDate)}</td>
            <td>
                <button class="btn btn-sm btn-warning me-1" onclick="editMenuItem(${item.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-sm btn-danger" onclick="deleteMenuItem(${item.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

async function filterMenuByCategory() {
    const category = document.getElementById('categoryFilter').value;
    
    try {
        let url = `${API_BASE_URL}/menuitems`;
        if (category) {
            url = `${API_BASE_URL}/menuitems/category/${category}`;
        }
        
        const response = await fetch(url);
        if (!response.ok) throw new Error('Failed to fetch menu items');
        
        const menuItems = await response.json();
        renderMenuItems(menuItems);
    } catch (error) {
        showAlert('menuAlert', 'Error filtering menu items: ' + error.message, 'danger');
    }
}

function showAddMenuItemModal() {
    document.getElementById('menuItemModalTitle').textContent = 'Add Menu Item';
    document.getElementById('menuItemId').value = '';
    document.getElementById('menuItemForm').reset();
    clearValidationErrors();
    
    const modal = new bootstrap.Modal(document.getElementById('menuItemModal'));
    modal.show();
}

async function editMenuItem(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/menuitems/${id}`);
        if (!response.ok) throw new Error('Failed to fetch menu item');
        
        const menuItem = await response.json();
        
        document.getElementById('menuItemModalTitle').textContent = 'Edit Menu Item';
        document.getElementById('menuItemId').value = menuItem.id;
        document.getElementById('itemName').value = menuItem.itemName;
        document.getElementById('category').value = menuItem.category;
        document.getElementById('price').value = menuItem.price;
        document.getElementById('availability').value = menuItem.availability.toString();
        
        clearValidationErrors();
        
        const modal = new bootstrap.Modal(document.getElementById('menuItemModal'));
        modal.show();
    } catch (error) {
        showAlert('menuAlert', 'Error loading menu item: ' + error.message, 'danger');
    }
}

async function saveMenuItem() {
    // Client-side validation
    const itemName = document.getElementById('itemName').value.trim();
    const category = document.getElementById('category').value;
    const price = parseFloat(document.getElementById('price').value);
    const availability = document.getElementById('availability').value === 'true';
    
    clearValidationErrors();
    let isValid = true;
    
    if (!itemName) {
        showFieldError('itemName', 'Item name is required');
        isValid = false;
    }
    
    if (!category) {
        showFieldError('category', 'Category is required');
        isValid = false;
    }
    
    if (!price || price <= 0) {
        showFieldError('price', 'Price must be a positive number');
        isValid = false;
    }
    
    if (!isValid) return;
    
    const id = document.getElementById('menuItemId').value;
    const menuItemData = {
        itemName: itemName,
        category: category,
        price: price,
        availability: availability
    };
    
    try {
        let response;
        if (id) {
            // Update existing
            response = await fetch(`${API_BASE_URL}/menuitems/${id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(menuItemData)
            });
        } else {
            // Create new
            response = await fetch(`${API_BASE_URL}/menuitems`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(menuItemData)
            });
        }
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || 'Failed to save menu item');
        }
        
        const modal = bootstrap.Modal.getInstance(document.getElementById('menuItemModal'));
        modal.hide();
        
        showAlert('menuAlert', 'Menu item saved successfully!', 'success');
        loadMenuItems();
    } catch (error) {
        showAlert('menuAlert', 'Error saving menu item: ' + error.message, 'danger');
    }
}

async function deleteMenuItem(id) {
    if (!confirm('Are you sure you want to delete this menu item?')) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/menuitems/${id}`, {
            method: 'DELETE'
        });
        
        if (!response.ok) throw new Error('Failed to delete menu item');
        
        showAlert('menuAlert', 'Menu item deleted successfully!', 'success');
        loadMenuItems();
    } catch (error) {
        showAlert('menuAlert', 'Error deleting menu item: ' + error.message, 'danger');
    }
}

// ==================== ORDERS ====================

async function loadOrders() {
    try {
        const response = await fetch(`${API_BASE_URL}/orders`);
        if (!response.ok) throw new Error('Failed to fetch orders');
        
        const orders = await response.json();
        renderOrders(orders);
    } catch (error) {
        showAlert('orderAlert', 'Error loading orders: ' + error.message, 'danger');
    }
}

function renderOrders(orders) {
    const tbody = document.getElementById('ordersTableBody');
    
    if (orders.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center py-4">
                    <div class="empty-state">
                        <i class="fas fa-shopping-cart"></i>
                        <h4>No Orders</h4>
                        <p>Place an order to see it here</p>
                    </div>
                </td>
            </tr>
        `;
        return;
    }
    
    tbody.innerHTML = orders.map(order => `
        <tr class="fade-in">
            <td><strong>#${order.id}</strong></td>
            <td>${order.customerName}</td>
            <td>
                <button class="btn btn-sm btn-info" onclick="viewOrderDetails(${order.id})">
                    <i class="fas fa-eye"></i> View Items (${order.orderItems.length})
                </button>
            </td>
            <td><strong>$${parseFloat(order.totalAmount).toFixed(2)}</strong></td>
            <td>
                <select class="form-select form-select-sm" onchange="updateOrderStatus(${order.id}, this.value)" 
                        style="width: auto; display: inline-block;">
                    <option value="Placed" ${order.orderStatus === 'Placed' ? 'selected' : ''}>Placed</option>
                    <option value="Preparing" ${order.orderStatus === 'Preparing' ? 'selected' : ''}>Preparing</option>
                    <option value="Delivered" ${order.orderStatus === 'Delivered' ? 'selected' : ''}>Delivered</option>
                </select>
            </td>
            <td>${formatDate(order.orderDate)}</td>
            <td>
                <button class="btn btn-sm btn-danger" onclick="deleteOrder(${order.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

async function showPlaceOrderModal() {
    try {
        // Load available menu items
        const response = await fetch(`${API_BASE_URL}/menuitems`);
        if (!response.ok) throw new Error('Failed to fetch menu items');
        
        const menuItems = await response.json();
        
        // Reset selected items
        selectedOrderItems = {};
        
        // Render menu items
        const menuItemsList = document.getElementById('menuItemsList');
        const availableItems = menuItems.filter(item => item.availability);
        
        if (availableItems.length === 0) {
            menuItemsList.innerHTML = '<p class="text-center text-muted">No available menu items</p>';
        } else {
            menuItemsList.innerHTML = availableItems.map(item => `
                <div class="menu-item-checkbox" data-id="${item.id}" onclick="toggleMenuItemSelection(${item.id})">
                    <input type="checkbox" id="menuItem_${item.id}" value="${item.id}">
                    <div class="menu-item-info">
                        <div class="name">${item.itemName}</div>
                        <div class="category">
                            <span class="badge badge-${item.category.toLowerCase().replace('-', '')}">${item.category}</span>
                        </div>
                    </div>
                    <div class="menu-item-price">$${parseFloat(item.price).toFixed(2)}</div>
                    <input type="number" class="form-control quantity-input" 
                           id="quantity_${item.id}" value="1" min="1" 
                           style="display: none;" onchange="updateQuantity(${item.id}, this.value)">
                </div>
            `).join('');
        }
        
        document.getElementById('customerName').value = '';
        document.getElementById('orderTotal').textContent = '0.00';
        clearValidationErrors();
        
        const modal = new bootstrap.Modal(document.getElementById('placeOrderModal'));
        modal.show();
    } catch (error) {
        showAlert('orderAlert', 'Error loading menu items: ' + error.message, 'danger');
    }
}

function toggleMenuItemSelection(itemId) {
    const checkbox = document.getElementById(`menuItem_${itemId}`);
    const quantityInput = document.getElementById(`quantity_${itemId}`);
    const container = document.querySelector(`.menu-item-checkbox[data-id="${itemId}"]`);
    
    checkbox.checked = !checkbox.checked;
    
    if (checkbox.checked) {
        container.classList.add('selected');
        quantityInput.style.display = 'block';
        selectedOrderItems[itemId] = {
            id: itemId,
            quantity: parseInt(quantityInput.value)
        };
    } else {
        container.classList.remove('selected');
        quantityInput.style.display = 'none';
        delete selectedOrderItems[itemId];
    }
    
    calculateOrderTotal();
}

function updateQuantity(itemId, quantity) {
    if (selectedOrderItems[itemId]) {
        selectedOrderItems[itemId].quantity = parseInt(quantity);
        calculateOrderTotal();
    }
}

function calculateOrderTotal() {
    const orderItems = Object.values(selectedOrderItems);
    
    if (orderItems.length === 0) {
        document.getElementById('orderTotal').textContent = '0.00';
        return;
    }
    
    // Fetch menu items to get prices
    fetch(`${API_BASE_URL}/menuitems`)
        .then(response => response.json())
        .then(menuItems => {
            let total = 0;
            orderItems.forEach(item => {
                const menuItem = menuItems.find(m => m.id === item.id);
                if (menuItem) {
                    total += parseFloat(menuItem.price) * item.quantity;
                }
            });
            document.getElementById('orderTotal').textContent = total.toFixed(2);
        });
}

async function placeOrder() {
    const customerName = document.getElementById('customerName').value.trim();
    const orderItems = Object.values(selectedOrderItems);
    
    clearValidationErrors();
    let isValid = true;
    
    if (!customerName) {
        showFieldError('customerName', 'Customer name is required');
        isValid = false;
    }
    
    if (orderItems.length === 0) {
        showAlert('orderAlert', 'Please select at least one item', 'danger');
        isValid = false;
    }
    
    if (!isValid) return;
    
    // Fetch menu items to get current prices
    try {
        const menuResponse = await fetch(`${API_BASE_URL}/menuitems`);
        const menuItems = await menuResponse.json();
        
        const orderData = {
            customerName: customerName,
            orderItems: orderItems.map(item => {
                const menuItem = menuItems.find(m => m.id === item.id);
                return {
                    menuItemId: item.id,
                    quantity: item.quantity
                };
            })
        };
        
        const response = await fetch(`${API_BASE_URL}/orders`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(orderData)
        });
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || 'Failed to place order');
        }
        
        const modal = bootstrap.Modal.getInstance(document.getElementById('placeOrderModal'));
        modal.hide();
        
        showAlert('orderAlert', 'Order placed successfully!', 'success');
        loadOrders();
    } catch (error) {
        showAlert('orderAlert', 'Error placing order: ' + error.message, 'danger');
    }
}

async function viewOrderDetails(orderId) {
    try {
        const response = await fetch(`${API_BASE_URL}/orders/${orderId}`);
        if (!response.ok) throw new Error('Failed to fetch order');
        
        const order = await response.json();
        
        const content = document.getElementById('orderDetailsContent');
        content.innerHTML = `
            <div class="mb-3">
                <strong>Order ID:</strong> #${order.id}
            </div>
            <div class="mb-3">
                <strong>Customer Name:</strong> ${order.customerName}
            </div>
            <div class="mb-3">
                <strong>Status:</strong> 
                <span class="badge badge-${order.orderStatus.toLowerCase()}">${order.orderStatus}</span>
            </div>
            <div class="mb-3">
                <strong>Order Date:</strong> ${formatDate(order.orderDate)}
            </div>
            <hr>
            <h6>Ordered Items:</h6>
            <div class="order-items-list">
                ${order.orderItems.map(item => `
                    <div class="order-item-row">
                        <div>
                            <strong>${item.itemName}</strong>
                            <br>
                            <small class="text-muted">$${parseFloat(item.price).toFixed(2)} x ${item.quantity}</small>
                        </div>
                        <div><strong>$${parseFloat(item.subtotal).toFixed(2)}</strong></div>
                    </div>
                `).join('')}
            </div>
            <hr>
            <div class="d-flex justify-content-between">
                <h5>Total Amount:</h5>
                <h5>$${parseFloat(order.totalAmount).toFixed(2)}</h5>
            </div>
        `;
        
        const modal = new bootstrap.Modal(document.getElementById('viewOrderModal'));
        modal.show();
    } catch (error) {
        showAlert('orderAlert', 'Error loading order details: ' + error.message, 'danger');
    }
}

async function updateOrderStatus(orderId, status) {
    try {
        const response = await fetch(`${API_BASE_URL}/orders/${orderId}/status?status=${status}`, {
            method: 'PUT'
        });
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || 'Failed to update order status');
        }
        
        showAlert('orderAlert', 'Order status updated successfully!', 'success');
    } catch (error) {
        showAlert('orderAlert', 'Error updating order status: ' + error.message, 'danger');
        loadOrders(); // Reload to reset the select
    }
}

async function deleteOrder(orderId) {
    if (!confirm('Are you sure you want to delete this order?')) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/orders/${orderId}`, {
            method: 'DELETE'
        });
        
        if (!response.ok) throw new Error('Failed to delete order');
        
        showAlert('orderAlert', 'Order deleted successfully!', 'success');
        loadOrders();
    } catch (error) {
        showAlert('orderAlert', 'Error deleting order: ' + error.message, 'danger');
    }
}

// ==================== UTILITY FUNCTIONS ====================

function showAlert(elementId, message, type) {
    const alertDiv = document.getElementById(elementId);
    alertDiv.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    
    // Auto-hide after 5 seconds
    setTimeout(() => {
        const alert = bootstrap.Alert.getOrCreateInstance(alertDiv.querySelector('.alert'));
        if (alert) alert.close();
    }, 5000);
}

function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function showFieldError(fieldId, message) {
    const field = document.getElementById(fieldId);
    const errorDiv = document.getElementById(fieldId + 'Error');
    
    field.classList.add('is-invalid');
    if (errorDiv) {
        errorDiv.textContent = message;
    }
}

function clearValidationErrors() {
    document.querySelectorAll('.is-invalid').forEach(field => {
        field.classList.remove('is-invalid');
    });
    document.querySelectorAll('.invalid-feedback').forEach(errorDiv => {
        errorDiv.textContent = '';
    });
}

