package restaurant;
import java.util.*;

public class RestaurantOrderingSystem {

    // -------- Table --------
    static class Table {
        private int tableNumber;
        private int capacity;
        private boolean isOccupied;
        private Order currentOrder;

        public Table(int tableNumber, int capacity) {
            this.tableNumber = tableNumber;
            this.capacity = capacity;
            this.isOccupied = false;
        }

        public void seatCustomer(Order order) {
            this.currentOrder = order;
            this.isOccupied = true;
        }

        public void freeTable() {
            this.currentOrder = null;
            this.isOccupied = false;
        }

        public String getStatus() {
            return isOccupied ? "Occupied" : "Available";
        }

        public int getTableNumber() {
            return tableNumber;
        }

        public Order getCurrentOrder() {
            return currentOrder;
        }
    }

    // -------- Customer --------
    static class Customer {
        private String name;
        private String contact;

        public Customer(String name, String contact) {
            this.name = name;
            this.contact = contact;
        }

        public String getDetails() {
            return name + " (" + contact + ")";
        }
    }

    // -------- MenuItem --------
    static class MenuItem {
        private int itemId;
        private String name;
        private double price;

        public MenuItem(int itemId, String name, double price) {
            this.itemId = itemId;
            this.name = name;
            this.price = price;
        }

        public int getItemId() { return itemId; }
        public String getName() { return name; }
        public double getPrice() { return price; }
    }

    // -------- OrderItem --------
    static class OrderItem {
        private MenuItem menuItem;
        private int quantity;

        public OrderItem(MenuItem menuItem, int quantity) {
            this.menuItem = menuItem;
            this.quantity = quantity;
        }

        public double calculatePrice() {
            return menuItem.getPrice() * quantity;
        }

        public String toString() {
            return menuItem.getName() + " x" + quantity + " = " + calculatePrice();
        }
    }

    // -------- Order --------
    static class Order {
        private int orderId;
        private Table table;
        private List<OrderItem> items;
        private String status;

        public Order(int orderId, Table table) {
            this.orderId = orderId;
            this.table = table;
            this.items = new ArrayList<>();
            this.status = "Pending";
        }

        public void addItem(MenuItem menuItem, int quantity) {
            items.add(new OrderItem(menuItem, quantity));
        }

        public double calculateTotal() {
            double total = 0;
            for (OrderItem item : items) {
                total += item.calculatePrice();
            }
            return total;
        }

        public List<OrderItem> getItems() {
            return items;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getStatus() {
            return status;
        }

        public Table getTable() {
            return table;
        }
    }

    // -------- KitchenTicket --------
    static class KitchenTicket {
        private int ticketId;
        private Order order;
        private String status;

        public KitchenTicket(int ticketId, Order order) {
            this.ticketId = ticketId;
            this.order = order;
            this.status = "In Kitchen";
        }

        public void updateStatus(String status) {
            this.status = status;
        }

        public void displayTicket() {
            System.out.println("\n--- Kitchen Ticket #" + ticketId + " ---");
            System.out.println("Status: " + status);
            for (OrderItem item : order.getItems()) {
                System.out.println(item);
            }
        }
    }

    // -------- Bill --------
    static class Bill {
        private int billId;
        private Order order;
        private double taxes;
        private double serviceCharge;
        private double discount;
        private double totalAmount;

        public Bill(int billId, Order order) {
            this.billId = billId;
            this.order = order;
            this.taxes = 0.1 * order.calculateTotal(); // 10% tax
            this.serviceCharge = 0.05 * order.calculateTotal(); // 5% service
            this.discount = 0;
            this.totalAmount = calculateTotal();
        }

        public double calculateTotal() {
            return order.calculateTotal() + taxes + serviceCharge - discount;
        }

        public void displayBill() {
            System.out.println("\n--- Bill #" + billId + " ---");
            for (OrderItem item : order.getItems()) {
                System.out.println(item);
            }
            System.out.println("Taxes: " + taxes);
            System.out.println("Service Charge: " + serviceCharge);
            System.out.println("Discount: " + discount);
            System.out.println("Total Amount: " + totalAmount);
        }

        public Order getOrder() {
            return order;
        }
    }

    // -------- Payment --------
    static class Payment {
        private int paymentId;
        private Bill bill;
        private double amountPaid;
        private String paymentMethod;
        private boolean isPaid;

        public Payment(int paymentId, Bill bill, double amountPaid, String paymentMethod) {
            this.paymentId = paymentId;
            this.bill = bill;
            this.amountPaid = amountPaid;
            this.paymentMethod = paymentMethod;
            this.isPaid = false;
        }

        public void processPayment() {
            if (amountPaid >= bill.calculateTotal()) {
                isPaid = true;
                bill.getOrder().getTable().freeTable();
                System.out.println("\nPayment successful. Table is now free.");
            } else {
                System.out.println("\nInsufficient payment.");
            }
        }

        public String getPaymentStatus() {
            return isPaid ? "Paid" : "Pending";
        }
    }

    // -------- MAIN PROGRAM --------
    public static void main(String[] args) {
        // Create Menu Items
        MenuItem pizza = new MenuItem(1, "Pizza", 250);
        MenuItem burger = new MenuItem(2, "Burger", 150);
        MenuItem pasta = new MenuItem(3, "Pasta", 200);

        // Create Table
        Table table1 = new Table(1, 4);

        // Create Order for Table 1
        Order order = new Order(101, table1);
        order.addItem(pizza, 2);
        order.addItem(burger, 1);
        table1.seatCustomer(order);

        // Display Kitchen Ticket
        KitchenTicket kt = new KitchenTicket(201, order);
        kt.displayTicket();

        // Generate Bill
        Bill bill = new Bill(301, order);
        bill.displayBill();

        // Process Payment
        Payment payment = new Payment(401, bill, 700, "Cash");
        payment.processPayment();

        // Show Table Status
        System.out.println("\nTable #" + table1.getTableNumber() + " Status: " + table1.getStatus());
    }
}

