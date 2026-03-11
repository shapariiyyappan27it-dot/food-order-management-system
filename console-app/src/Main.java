import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Console-based Food Order Management System
 * Demonstrates Core Java concepts: classes, objects, ArrayList, HashMap, loops, conditionals, methods
 */
class MenuItem {
    private int itemId;
    private String itemName;
    private String category;
    private double price;
    private boolean availability;
    private LocalDateTime createdDate;
    
    private static int idCounter = 1;
    
    public MenuItem(String itemName, String category, double price, boolean availability) {
        this.itemId = idCounter++;
        this.itemName = itemName;
        this.category = category;
        this.price = price;
        this.availability = availability;
        this.createdDate = LocalDateTime.now();
    }
    
    // Getters
    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailability() { return availability; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    
    // Setters
    public void setItemName(String itemName) { this.itemName = itemName; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setAvailability(boolean availability) { this.availability = availability; }
    
    // Reset ID counter (useful for testing)
    public static void resetIdCounter() { idCounter = 1; }
    public static void setIdCounter(int counter) { idCounter = counter; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("| %-5d | %-20s | %-10s | $%-8.2f | %-10s | %-20s |",
                itemId, itemName, category, price, availability ? "Available" : "Unavailable",
                createdDate.format(formatter));
    }
}

class OrderItem {
    private MenuItem menuItem;
    private int quantity;
    private double subtotal;
    
    public OrderItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.subtotal = menuItem.getPrice() * quantity;
    }
    
    public MenuItem getMenuItem() { return menuItem; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return subtotal; }
    
    @Override
    public String toString() {
        return String.format("%s x %d = $%.2f", menuItem.getItemName(), quantity, subtotal);
    }
}

class Order {
    private int orderId;
    private String customerName;
    private HashMap<Integer, OrderItem> orderedItems;
    private double totalAmount;
    private String orderStatus;
    private LocalDateTime orderDate;
    
    private static int idCounter = 1;
    
    public Order(String customerName) {
        this.orderId = idCounter++;
        this.customerName = customerName;
        this.orderedItems = new HashMap<>();
        this.totalAmount = 0;
        this.orderStatus = "Placed";
        this.orderDate = LocalDateTime.now();
    }
    
    public void addItem(MenuItem menuItem, int quantity) {
        if (!menuItem.isAvailability()) {
            System.out.println("Error: Item is not available!");
            return;
        }
        
        if (orderedItems.containsKey(menuItem.getItemId())) {
            // Update quantity if item already exists
            OrderItem existingItem = orderedItems.get(menuItem.getItemId());
            int newQuantity = existingItem.getQuantity() + quantity;
            orderedItems.put(menuItem.getItemId(), new OrderItem(menuItem, newQuantity));
        } else {
            orderedItems.put(menuItem.getItemId(), new OrderItem(menuItem, quantity));
        }
        calculateTotal();
    }
    
    public void removeItem(int itemId) {
        if (orderedItems.containsKey(itemId)) {
            orderedItems.remove(itemId);
            calculateTotal();
        } else {
            System.out.println("Error: Item not found in order!");
        }
    }
    
    private void calculateTotal() {
        totalAmount = orderedItems.values().stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
    }
    
    // Getters
    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public HashMap<Integer, OrderItem> getOrderedItems() { return orderedItems; }
    public double getTotalAmount() { return totalAmount; }
    public String getOrderStatus() { return orderStatus; }
    public LocalDateTime getOrderDate() { return orderDate; }
    
    // Setters
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    
    // Reset ID counter
    public static void resetIdCounter() { idCounter = 1; }
    public static void setIdCounter(int counter) { idCounter = counter; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("\n========================================\n");
        sb.append(String.format("Order ID: %d\n", orderId));
        sb.append(String.format("Customer Name: %s\n", customerName));
        sb.append("Ordered Items:\n");
        for (OrderItem item : orderedItems.values()) {
            sb.append("  - ").append(item.toString()).append("\n");
        }
        sb.append(String.format("Total Amount: $%.2f\n", totalAmount));
        sb.append(String.format("Order Status: %s\n", orderStatus));
        sb.append(String.format("Order Date: %s\n", orderDate.format(formatter)));
        sb.append("========================================\n");
        return sb.toString();
    }
}

public class Main {
    private static ArrayList<MenuItem> menuItems = new ArrayList<>();
    private static ArrayList<Order> orders = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        // Initialize with some sample menu items
        initializeSampleData();
        
        int choice;
        do {
            displayMainMenu();
            choice = getChoice();
            
            switch (choice) {
                case 1:
                    menuItemManagement();
                    break;
                case 2:
                    orderManagement();
                    break;
                case 3:
                    searchMenuByCategory();
                    break;
                case 4:
                    System.out.println("Thank you for using Food Order Management System!");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 4);
        
        scanner.close();
    }
    
    private static void displayMainMenu() {
        System.out.println("\n========================================");
        System.out.println("   FOOD ORDER MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Menu Item Management");
        System.out.println("2. Order Management");
        System.out.println("3. Search Menu by Category");
        System.out.println("4. Exit");
        System.out.println("========================================");
        System.out.print("Enter your choice: ");
    }
    
    private static void menuItemManagement() {
        int choice;
        do {
            displayMenuItemMenu();
            choice = getChoice();
            
            switch (choice) {
                case 1:
                    addMenuItem();
                    break;
                case 2:
                    viewAllMenuItems();
                    break;
                case 3:
                    updateMenuItem();
                    break;
                case 4:
                    deleteMenuItem();
                    break;
                case 5:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 5);
    }
    
    private static void displayMenuItemMenu() {
        System.out.println("\n--- MENU ITEM MANAGEMENT ---");
        System.out.println("1. Add Menu Item");
        System.out.println("2. View All Menu Items");
        System.out.println("3. Update Menu Item");
        System.out.println("4. Delete Menu Item");
        System.out.println("5. Back to Main Menu");
        System.out.print("Enter your choice: ");
    }
    
    private static void orderManagement() {
        int choice;
        do {
            displayOrderMenu();
            choice = getChoice();
            
            switch (choice) {
                case 1:
                    placeOrder();
                    break;
                case 2:
                    viewAllOrders();
                    break;
                case 3:
                    updateOrderStatus();
                    break;
                case 4:
                    viewOrderDetails();
                    break;
                case 5:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 5);
    }
    
    private static void displayOrderMenu() {
        System.out.println("\n--- ORDER MANAGEMENT ---");
        System.out.println("1. Place New Order");
        System.out.println("2. View All Orders");
        System.out.println("3. Update Order Status");
        System.out.println("4. View Order Details");
        System.out.println("5. Back to Main Menu");
        System.out.print("Enter your choice: ");
    }
    
    private static void initializeSampleData() {
        // Add some sample menu items
        menuItems.add(new MenuItem("Veg Biryani", "Veg", 150.00, true));
        menuItems.add(new MenuItem("Chicken Biryani", "Non-Veg", 200.00, true));
        menuItems.add(new MenuItem("Paneer Tikka", "Veg", 180.00, true));
        menuItems.add(new MenuItem("Chicken Curry", "Non-Veg", 220.00, true));
        menuItems.add(new MenuItem("Masala Tea", "Beverage", 30.00, true));
        menuItems.add(new MenuItem("Coffee", "Beverage", 40.00, true));
        menuItems.add(new MenuItem("Butter Chicken", "Non-Veg", 280.00, true));
        menuItems.add(new MenuItem("Palak Paneer", "Veg", 160.00, true));
        
        // Set ID counters appropriately after adding sample data
        MenuItem.setIdCounter(10);
        Order.setIdCounter(1);
        
        System.out.println("Sample menu items loaded successfully!");
    }
    
    // ==================== MENU ITEM METHODS ====================
    
    private static void addMenuItem() {
        System.out.println("\n--- ADD MENU ITEM ---");
        
        // Get item name with validation
        String itemName;
        do {
            System.out.print("Enter Item Name: ");
            itemName = scanner.nextLine().trim();
            if (itemName.isEmpty()) {
                System.out.println("Error: Item Name cannot be empty!");
            }
        } while (itemName.isEmpty());
        
        // Get category with validation
        String category;
        do {
            System.out.print("Enter Category (Veg/Non-Veg/Beverage): ");
            category = scanner.nextLine().trim();
            if (!isValidCategory(category)) {
                System.out.println("Error: Category must be Veg, Non-Veg, or Beverage!");
            }
        } while (!isValidCategory(category));
        
        // Get price with validation
        double price;
        do {
            System.out.print("Enter Price: ");
            try {
                price = Double.parseDouble(scanner.nextLine().trim());
                if (price <= 0) {
                    System.out.println("Error: Price must be positive!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number!");
                price = -1;
            }
        } while (price <= 0);
        
        // Get availability
        System.out.print("Is Item Available? (true/false): ");
        boolean availability = Boolean.parseBoolean(scanner.nextLine().trim());
        
        MenuItem newItem = new MenuItem(itemName, category, price, availability);
        menuItems.add(newItem);
        
        System.out.println("Menu Item added successfully!");
        System.out.println(newItem);
    }
    
    private static boolean isValidCategory(String category) {
        return category.equalsIgnoreCase("Veg") || 
               category.equalsIgnoreCase("Non-Veg") || 
               category.equalsIgnoreCase("Beverage");
    }
    
    private static void viewAllMenuItems() {
        System.out.println("\n--- ALL MENU ITEMS ---");
        if (menuItems.isEmpty()) {
            System.out.println("No menu items found!");
            return;
        }
        
        System.out.println("+=======+====================+===========+============+============+======================+");
        System.out.println("| ID    | Item Name          | Category  | Price      | Availability | Created Date       |");
        System.out.println("+=======+====================+===========+============+============+======================+");
        for (MenuItem item : menuItems) {
            System.out.println(item);
        }
        System.out.println("+=======+====================+===========+============+============+======================+");
    }
    
    private static void updateMenuItem() {
        System.out.println("\n--- UPDATE MENU ITEM ---");
        viewAllMenuItems();
        
        System.out.print("Enter Item ID to update: ");
        int itemId = getChoice();
        
        MenuItem itemToUpdate = findMenuItemById(itemId);
        if (itemToUpdate == null) {
            System.out.println("Error: Menu item not found!");
            return;
        }
        
        System.out.println("Current details: " + itemToUpdate);
        
        // Update item name
        System.out.print("Enter new Item Name (press Enter to keep current): ");
        String itemName = scanner.nextLine().trim();
        if (!itemName.isEmpty()) {
            itemToUpdate.setItemName(itemName);
        }
        
        // Update category
        System.out.print("Enter new Category (Veg/Non-Veg/Beverage, press Enter to keep current): ");
        String category = scanner.nextLine().trim();
        if (!category.isEmpty()) {
            if (isValidCategory(category)) {
                itemToUpdate.setCategory(category);
            } else {
                System.out.println("Error: Invalid category! Keeping current value.");
            }
        }
        
        // Update price
        System.out.print("Enter new Price (press Enter to keep current): ");
        String priceStr = scanner.nextLine().trim();
        if (!priceStr.isEmpty()) {
            try {
                double price = Double.parseDouble(priceStr);
                if (price > 0) {
                    itemToUpdate.setPrice(price);
                } else {
                    System.out.println("Error: Price must be positive! Keeping current value.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid price format! Keeping current value.");
            }
        }
        
        // Update availability
        System.out.print("Is Item Available? (true/false, press Enter to keep current): ");
        String availStr = scanner.nextLine().trim();
        if (!availStr.isEmpty()) {
            itemToUpdate.setAvailability(Boolean.parseBoolean(availStr));
        }
        
        System.out.println("Menu Item updated successfully!");
        System.out.println(itemToUpdate);
    }
    
    private static void deleteMenuItem() {
        System.out.println("\n--- DELETE MENU ITEM ---");
        viewAllMenuItems();
        
        System.out.print("Enter Item ID to delete: ");
        int itemId = getChoice();
        
        MenuItem itemToDelete = findMenuItemById(itemId);
        if (itemToDelete == null) {
            System.out.println("Error: Menu item not found!");
            return;
        }
        
        menuItems.remove(itemToDelete);
        System.out.println("Menu Item deleted successfully!");
    }
    
    private static MenuItem findMenuItemById(int itemId) {
        for (MenuItem item : menuItems) {
            if (item.getItemId() == itemId) {
                return item;
            }
        }
        return null;
    }
    
    // ==================== ORDER METHODS ====================
    
    private static void placeOrder() {
        System.out.println("\n--- PLACE NEW ORDER ---");
        
        // Get customer name with validation
        String customerName;
        do {
            System.out.print("Enter Customer Name: ");
            customerName = scanner.nextLine().trim();
            if (customerName.isEmpty()) {
                System.out.println("Error: Customer Name cannot be empty!");
            }
        } while (customerName.isEmpty());
        
        Order newOrder = new Order(customerName);
        
        boolean addMore = true;
        while (addMore) {
            viewAllMenuItems();
            System.out.print("Enter Item ID to add to order (0 to finish): ");
            int itemId = getChoice();
            
            if (itemId == 0) {
                addMore = false;
                continue;
            }
            
            MenuItem menuItem = findMenuItemById(itemId);
            if (menuItem == null) {
                System.out.println("Error: Menu item not found!");
                continue;
            }
            
            if (!menuItem.isAvailability()) {
                System.out.println("Error: Item is not available!");
                continue;
            }
            
            // Get quantity
            int quantity;
            do {
                System.out.print("Enter Quantity: ");
                quantity = getChoice();
                if (quantity <= 0) {
                    System.out.println("Error: Quantity must be at least 1!");
                }
            } while (quantity <= 0);
            
            newOrder.addItem(menuItem, quantity);
            System.out.println("Item added to order!");
            
            System.out.print("Add more items? (yes/no): ");
            addMore = scanner.nextLine().trim().equalsIgnoreCase("yes");
        }
        
        if (newOrder.getOrderedItems().isEmpty()) {
            System.out.println("Error: Order must have at least one item!");
            return;
        }
        
        orders.add(newOrder);
        System.out.println("Order placed successfully!");
        System.out.println(newOrder);
    }
    
    private static void viewAllOrders() {
        System.out.println("\n--- ALL ORDERS ---");
        if (orders.isEmpty()) {
            System.out.println("No orders found!");
            return;
        }
        
        for (Order order : orders) {
            System.out.println(order);
        }
    }
    
    private static void updateOrderStatus() {
        System.out.println("\n--- UPDATE ORDER STATUS ---");
        viewAllOrders();
        
        System.out.print("Enter Order ID to update: ");
        int orderId = getChoice();
        
        Order orderToUpdate = findOrderById(orderId);
        if (orderToUpdate == null) {
            System.out.println("Error: Order not found!");
            return;
        }
        
        System.out.println("Current Status: " + orderToUpdate.getOrderStatus());
        System.out.println("Available statuses: Placed, Preparing, Delivered");
        
        String newStatus;
        do {
            System.out.print("Enter new Status: ");
            newStatus = scanner.nextLine().trim();
            if (!isValidOrderStatus(newStatus)) {
                System.out.println("Error: Status must be Placed, Preparing, or Delivered!");
            }
        } while (!isValidOrderStatus(newStatus));
        
        orderToUpdate.setOrderStatus(newStatus);
        System.out.println("Order status updated successfully!");
    }
    
    private static boolean isValidOrderStatus(String status) {
        return status.equalsIgnoreCase("Placed") || 
               status.equalsIgnoreCase("Preparing") || 
               status.equalsIgnoreCase("Delivered");
    }
    
    private static void viewOrderDetails() {
        System.out.println("\n--- VIEW ORDER DETAILS ---");
        viewAllOrders();
        
        System.out.print("Enter Order ID to view details: ");
        int orderId = getChoice();
        
        Order order = findOrderById(orderId);
        if (order == null) {
            System.out.println("Error: Order not found!");
            return;
        }
        
        System.out.println(order);
    }
    
    private static Order findOrderById(int orderId) {
        for (Order order : orders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }
        return null;
    }
    
    // ==================== SEARCH METHODS ====================
    
    private static void searchMenuByCategory() {
        System.out.println("\n--- SEARCH MENU BY CATEGORY ---");
        System.out.print("Enter Category to search (Veg/Non-Veg/Beverage): ");
        String category = scanner.nextLine().trim();
        
        if (!isValidCategory(category)) {
            System.out.println("Error: Invalid category!");
            return;
        }
        
        ArrayList<MenuItem> filteredItems = new ArrayList<>();
        for (MenuItem item : menuItems) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                filteredItems.add(item);
            }
        }
        
        if (filteredItems.isEmpty()) {
            System.out.println("No items found in " + category + " category!");
            return;
        }
        
        System.out.println("\n--- MENU ITEMS IN " + category.toUpperCase() + " CATEGORY ---");
        System.out.println("+=======+====================+===========+============+============+======================+");
        System.out.println("| ID    | Item Name          | Category  | Price      | Availability | Created Date       |");
        System.out.println("+=======+====================+===========+============+============+======================+");
        for (MenuItem item : filteredItems) {
            System.out.println(item);
        }
        System.out.println("+=======+====================+===========+============+============+======================+");
    }
    
    // ==================== UTILITY METHODS ====================
    
    private static int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

