import java.util.ArrayList;
import java.util.Scanner;

// ===================== ABSTRACTION =====================
abstract class FoodItem {
    private int itemId;
    private String name;
    private double price;
    private int quantity;

    public FoodItem(int itemId, String name, double price, int quantity) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getItemId()         { return itemId; }
    public String getName()        { return name; }
    public double getPrice()       { return price; }
    public int getQuantity()       { return quantity; }
    public void setQuantity(int q) { this.quantity = q; }

    public abstract void displayDetails();

    public double calculateCost(int qty) {
        return price * qty;
    }
}

// ===================== INHERITANCE =====================
class Burger extends FoodItem {
    private String pattyType;

    public Burger(int id, String name, double price, int qty, String pattyType) {
        super(id, name, price, qty);
        this.pattyType = pattyType;
    }

    @Override
    public void displayDetails() {
        System.out.printf("  [%d] %-22s | Patty: %-8s | Tk. %.2f | Stock: %d%n",
                getItemId(), getName(), pattyType, getPrice(), getQuantity());
    }
}

class Pizza extends FoodItem {
    private String size;

    public Pizza(int id, String name, double price, int qty, String size) {
        super(id, name, price, qty);
        this.size = size;
    }

    @Override
    public void displayDetails() {
        System.out.printf("  [%d] %-22s | Size: %-8s  | Tk. %.2f | Stock: %d%n",
                getItemId(), getName(), size, getPrice(), getQuantity());
    }
}

class Drink extends FoodItem {
    private int volumeMl;

    public Drink(int id, String name, double price, int qty, int volumeMl) {
        super(id, name, price, qty);
        this.volumeMl = volumeMl;
    }

    @Override
    public void displayDetails() {
        System.out.printf("  [%d] %-22s | Vol: %-5dml   | Tk. %.2f | Stock: %d%n",
                getItemId(), getName(), volumeMl, getPrice(), getQuantity());
    }
}

// ===================== CUSTOMER =====================
class Customer {
    private String name;
    private String phone;
    private String address;

    public Customer(String name, String phone, String address) {
        this.name = name;
        this.phone = phone;
        this.address = address;
    }

    public String getName()    { return name; }
    public String getPhone()   { return phone; }
    public String getAddress() { return address; }
}

// ===================== ORDER ITEM =====================
class OrderItem {
    private FoodItem foodItem;
    private int qty;

    public OrderItem(FoodItem item, int qty) {
        this.foodItem = item;
        this.qty = qty;
    }

    public FoodItem getFoodItem() { return foodItem; }
    public int getQty()           { return qty; }
    public double getSubtotal()   { return foodItem.calculateCost(qty); }
}

// ===================== BILL CALCULATOR =====================
class BillCalculator {
    private static final double TAX_RATE      = 0.05;  // 5% VAT
    private static final double DISCOUNT_RATE = 0.10;  // 10% discount if total > 500

    private double subtotal;
    private double discount;
    private double tax;
    private double grandTotal;

    // Core bill calculation logic
    public void calculate(double subtotal) {
        this.subtotal = subtotal;

        // Apply 10% discount for orders above Tk. 500
        this.discount = (subtotal > 500) ? subtotal * DISCOUNT_RATE : 0;

        double afterDiscount = subtotal - discount;

        // Apply 5% VAT on discounted amount
        this.tax = afterDiscount * TAX_RATE;

        this.grandTotal = afterDiscount + tax;
    }

    public double getSubtotal()   { return subtotal; }
    public double getDiscount()   { return discount; }
    public double getTax()        { return tax; }
    public double getGrandTotal() { return grandTotal; }

    // Display the full bill breakdown
    public void printBill(Customer customer, ArrayList<OrderItem> items, int orderId) {
        System.out.println("\n+==========================================+");
        System.out.println("|          QuickBite Delivery              |");
        System.out.println("|             FINAL BILL                   |");
        System.out.println("+==========================================+");
        System.out.printf ("|  Order ID  : #%-27d|%n", orderId);
        System.out.printf ("|  Customer  : %-27s|%n", customer.getName());
        System.out.printf ("|  Phone     : %-27s|%n", customer.getPhone());
        System.out.printf ("|  Address   : %-27s|%n", customer.getAddress());
        System.out.println("+==========================================+");
        System.out.printf ("|  %-18s  %4s  %10s     |%n", "Item", "Qty", "Subtotal");
        System.out.println("+------------------------------------------+");

        for (OrderItem oi : items) {
            System.out.printf("|  %-18s  x%-3d  Tk.%7.2f     |%n",
                    oi.getFoodItem().getName(), oi.getQty(), oi.getSubtotal());
        }

        System.out.println("+==========================================+");
        System.out.printf ("|  %-28s Tk.%7.2f  |%n", "Subtotal:",        subtotal);

        if (discount > 0) {
            System.out.printf("|  %-28s Tk.%7.2f  |%n", "Discount (10%):", discount);
        } else {
            System.out.println("|  Discount : None (Order below Tk.500)   |");
        }

        System.out.printf ("|  %-28s Tk.%7.2f  |%n", "VAT (5%):",        tax);
        System.out.println("+==========================================+");
        System.out.printf ("|  %-28s Tk.%7.2f  |%n", "*** GRAND TOTAL ***", grandTotal);
        System.out.println("+==========================================+");
        System.out.println("|   Thank you for ordering with us!        |");
        System.out.println("|        Enjoy your meal!                  |");
        System.out.println("+==========================================+");
    }
}

// ===================== ORDER =====================
class Order {
    private static int orderCounter = 1000;
    private int orderId;
    private Customer customer;
    private ArrayList<OrderItem> items;
    private BillCalculator billCalculator;

    public Order(Customer customer) {
        this.orderId        = ++orderCounter;
        this.customer       = customer;
        this.items          = new ArrayList<>();
        this.billCalculator = new BillCalculator();
    }

    public void addItem(FoodItem item, int qty) {
        items.add(new OrderItem(item, qty));
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    // Calculate raw subtotal from all order items
    public double getRawSubtotal() {
        double total = 0;
        for (OrderItem oi : items) total += oi.getSubtotal();
        return total;
    }

    // Generate and print the complete bill
    public void generateBill() {
        double subtotal = getRawSubtotal();
        billCalculator.calculate(subtotal);   // <-- runs full bill calculation
        billCalculator.printBill(customer, items, orderId);
    }
}

// ===================== MAIN SYSTEM =====================
public class FoodOrderingSystem {

    static ArrayList<FoodItem> menu = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadMenu();

        System.out.println("+==========================================+");
        System.out.println("|     Welcome to QuickBite Delivery!       |");
        System.out.println("+==========================================+");

        Customer customer = registerCustomer();

        boolean running = true;
        while (running) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println(" 1. Browse Menu & Place Order");
            System.out.println(" 2. Exit");
            System.out.print("Choose: ");
            int choice = getInt();

            switch (choice) {
                case 1: placeOrder(customer); break;
                case 2:
                    running = false;
                    System.out.println("\nGoodbye! Come back soon!\n");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    static void loadMenu() {
        menu.add(new Burger(1, "Classic Beef Burger",   150.0, 20, "Beef"));
        menu.add(new Burger(2, "Crispy Chicken Burger", 130.0, 15, "Chicken"));
        menu.add(new Burger(3, "Veggie Burger",         100.0, 10, "Veggie"));
        menu.add(new Pizza(4,  "Margherita Pizza",      200.0, 10, "Medium"));
        menu.add(new Pizza(5,  "Pepperoni Pizza",       250.0,  8, "Large"));
        menu.add(new Pizza(6,  "BBQ Chicken Pizza",     270.0,  6, "Large"));
        menu.add(new Drink(7,  "Cola",                   30.0, 50,  330));
        menu.add(new Drink(8,  "Orange Juice",           40.0, 30,  250));
        menu.add(new Drink(9,  "Water Bottle",           20.0, 60,  500));
    }

    static Customer registerCustomer() {
        System.out.println("\n--- Customer Registration ---");
        System.out.print("Enter your name    : ");
        String name = sc.nextLine().trim();
        System.out.print("Enter phone number : ");
        String phone = sc.nextLine().trim();
        System.out.print("Enter address      : ");
        String address = sc.nextLine().trim();
        System.out.println("Welcome, " + name + "! Registration successful.");
        return new Customer(name, phone, address);
    }

    static void placeOrder(Customer customer) {
        Order order = new Order(customer);
        boolean adding = true;

        while (adding) {
            displayMenu();
            System.out.print("\nEnter item ID to add (0 to finish & see bill): ");
            int id = getInt();

            if (id == 0) {
                adding = false;
            } else {
                FoodItem item = findItem(id);
                if (item == null) {
                    System.out.println("Item not found. Try again.");
                } else {
                    System.out.print("Enter quantity: ");
                    int qty = getInt();
                    if (qty <= 0) {
                        System.out.println("Quantity must be at least 1.");
                    } else if (qty > item.getQuantity()) {
                        System.out.println("Sorry, only " + item.getQuantity() + " in stock.");
                    } else {
                        order.addItem(item, qty);
                        item.setQuantity(item.getQuantity() - qty);
                        System.out.printf("Added: %dx %s  (Line total: Tk. %.2f)%n",
                                qty, item.getName(), item.getPrice() * qty);
                    }
                }
            }
        }

        if (order.isEmpty()) {
            System.out.println("No items ordered. Returning to main menu.");
        } else {
            order.generateBill();   // <-- triggers BillCalculator
        }
    }

    static void displayMenu() {
        System.out.println("\n+==========================================+");
        System.out.println("|               FOOD MENU                  |");
        System.out.println("+==========================================+");
        System.out.println("\n  --- BURGERS ---");
        for (FoodItem item : menu)
            if (item instanceof Burger) item.displayDetails();
        System.out.println("\n  --- PIZZAS ---");
        for (FoodItem item : menu)
            if (item instanceof Pizza) item.displayDetails();
        System.out.println("\n  --- DRINKS ---");
        for (FoodItem item : menu)
            if (item instanceof Drink) item.displayDetails();
        System.out.println("+==========================================+");
    }

    static FoodItem findItem(int id) {
        for (FoodItem item : menu)
            if (item.getItemId() == id) return item;
        return null;
    }

    static int getInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
