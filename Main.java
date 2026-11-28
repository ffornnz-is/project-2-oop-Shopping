// Nasser hussain alfaifi
//446804115

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

class InvalidProductException extends Exception {
    public InvalidProductException(String msg) { super(msg); }
}

class ProductNotFoundException extends Exception {
    public ProductNotFoundException(String msg) { super(msg); }
}

class InsufficientQuantityException extends Exception {
    public InsufficientQuantityException(String msg) { super(msg); }
}

class Product implements Cloneable {
    protected int productId;
    protected String productName;
    protected double price;
    protected int quantity;

    public Product(int productId, String productName, double price, int quantity)
            throws InvalidProductException {
        if (price < 0)
            throw new InvalidProductException("Product price cannot be negative.");
        if (quantity <= 0)
            throw new InvalidProductException("Product quantity must be greater than zero.");
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    public int getProductId()       { return productId; }
    public String getProductName()  { return productName; }
    public double getPrice()        { return price; }
    public int getQuantity()        { return quantity; }
    public void setQuantity(int q)  { quantity = q; }

    public double calculatePrice() {
        return price * quantity;
    }

    public void displayProductDetails() {
        System.out.printf("ID: %d | %-12s | SAR %.0f | Stock: %d", productId, productName, price, quantity);
    }

    public Product copyWithQuantity(int q) {
        try {
            Product copy = (Product) super.clone();
            copy.quantity = q;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}

class ElectronicProduct extends Product {
    private int warrantyPeriod; 
    private String brand;

    public ElectronicProduct(int id, String name, double price, int qty,
                             int warrantyPeriod, String brand) throws InvalidProductException {
        super(id, name, price, qty);
        this.warrantyPeriod = warrantyPeriod;
        this.brand = brand;
    }

    @Override
    public void displayProductDetails() {
        super.displayProductDetails();
        System.out.println(" | Brand: " + brand + " | Warranty: " + warrantyPeriod + " months");
    }
}

class ClothingProduct extends Product {
    private String size;
    private String material;

    public ClothingProduct(int id, String name, double price, int qty,
                           String size, String material) throws InvalidProductException {
        super(id, name, price, qty);
        this.size = size;
        this.material = material;
    }

    @Override
    public void displayProductDetails() {
        super.displayProductDetails();
        System.out.println(" | Size: " + size + " | Material: " + material);
    }
}

class FoodProduct extends Product {
    private LocalDate expiryDate;
    private LocalDate manufacturingDate;

    public FoodProduct(int id, String name, double price, int qty,
                       LocalDate expiryDate, LocalDate manufacturingDate) throws InvalidProductException {
        super(id, name, price, qty);
        this.expiryDate = expiryDate;
        this.manufacturingDate = manufacturingDate;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    @Override
    public void displayProductDetails() {
        super.displayProductDetails();
        System.out.println(" | Manufactured: " + manufacturingDate + " | Expires: " + expiryDate);
    }
}

class ShoppingCart {
    private ArrayList<Product> items = new ArrayList<>();

    private Product findInCart(int id) {
        return items.stream().filter(p -> p.getProductId() == id).findFirst().orElse(null);
    }

    public void addProduct(Product product, int qty)
            throws InvalidProductException, InsufficientQuantityException {
        if (qty <= 0)
            throw new InvalidProductException("Product quantity must be greater than zero.");
        if (product instanceof FoodProduct && ((FoodProduct) product).isExpired())
            throw new InvalidProductException("Expired food products cannot be added to the cart.");

        Product existing = findInCart(product.getProductId());
        int inCart = (existing == null) ? 0 : existing.getQuantity();
        if (inCart + qty > product.getQuantity())
            throw new InsufficientQuantityException("Cannot purchase more than available stock ("
                    + (product.getQuantity() - inCart) + " left).");

        if (existing == null)
            items.add(product.copyWithQuantity(qty));
        else
            existing.setQuantity(inCart + qty);
        System.out.println(product.getProductName() + " added to the cart.");
    }

    public void removeProduct(int id) throws ProductNotFoundException {
        Product p = findInCart(id);
        if (p == null)
            throw new ProductNotFoundException("Product with ID " + id + " does not exist in the cart.");
        items.remove(p);
        System.out.println(p.getProductName() + " removed from the cart.");
    }

    public double calculateTotal() {
        return items.stream().mapToDouble(p -> p.calculatePrice()).sum();
    }

    public double calculateDiscount() {
        return items.stream()
                .filter(p -> p.getPrice() > 0)
                .mapToDouble(p -> p.calculatePrice() * 0.10)
                .sum();
    }

    public void displayCart() {
        if (items.isEmpty()) {
            System.out.println("\nShopping Cart is empty.");
            return;
        }
        System.out.println("\nShopping Cart:\n");
        items.forEach(p -> System.out.printf("%-12s SAR %.0f%n", p.getProductName(), p.calculatePrice()));
        System.out.printf("%nTotal Amount: SAR %.0f%n", calculateTotal());
        System.out.printf("%nDiscount (10%%): SAR %.0f%n", calculateDiscount());
        System.out.printf("%nFinal Amount: SAR %.0f%n", calculateTotal() - calculateDiscount());
    }

    public void generateBill() {
        if (items.isEmpty()) {
            System.out.println("\nCart is empty. Nothing to bill.");
            return;
        }
        System.out.println("\n========== FINAL BILL ==========");
        items.forEach(p -> System.out.printf("%-12s x%d   SAR %.0f%n",
                p.getProductName(), p.getQuantity(), p.calculatePrice()));
        System.out.println("--------------------------------");
        System.out.printf("Total Amount:   SAR %.0f%n", calculateTotal());
        System.out.printf("Discount (10%%): SAR %.0f%n", calculateDiscount());
        System.out.printf("Final Amount:   SAR %.0f%n", calculateTotal() - calculateDiscount());
        System.out.println("================================");
    }
}

public class Main {
    static ArrayList<Product> products = new ArrayList<>();
    static ShoppingCart cart = new ShoppingCart();
    static Scanner input = new Scanner(System.in);

    static Product findProduct(int id) {
        return products.stream().filter(p -> p.getProductId() == id).findFirst().orElse(null);
    }

    static void loadProducts() {
        try {
            LocalDate today = LocalDate.now();
            products.add(new ElectronicProduct(10, "Laptop", 3400, 5, 24, "Dell"));
            products.add(new ElectronicProduct(20, "Mobile", 1700, 10, 12, "Samsung"));
            products.add(new ElectronicProduct(30, "Headphones", 330, 20, 12, "Sony"));
            products.add(new ClothingProduct(40, "T-Shirt", 80, 30, "M", "Cotton"));
            products.add(new FoodProduct(50, "Rice", 45, 50, today.plusDays(365), today.minusDays(30)));
            products.add(new FoodProduct(60, "Old Yogurt", 8, 10, today.minusDays(1), today.minusDays(20)));
        } catch (InvalidProductException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void displayProducts() {
        System.out.println("\nAvailable Products:");
        products.forEach(p -> p.displayProductDetails());

        System.out.println("\nProducts costing more than SAR 500:");
        products.stream()
                .filter(p -> p.getPrice() > 500)
                .forEach(p -> System.out.printf("%-12s SAR %.0f%n", p.getProductName(), p.getPrice()));

        System.out.println("\nElectronics Products:");
        products.stream()
                .filter(p -> p instanceof ElectronicProduct)
                .forEach(p -> System.out.printf("%-12s SAR %.0f%n", p.getProductName(), p.getPrice()));
    }

    static void sortProductsByPrice() {
        System.out.println("\nProducts sorted by price:");
        products.stream()
                .sorted((a, b) -> Double.compare(a.getPrice(), b.getPrice()))
                .forEach(p -> p.displayProductDetails());
    }

    static void addToCart() {
        System.out.print("Enter product ID: ");
        int id = input.nextInt();
        Product p = findProduct(id);
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }
        System.out.print("Enter quantity: ");
        int qty = input.nextInt();
        try {
            cart.addProduct(p, qty);
        } catch (InvalidProductException | InsufficientQuantityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void removeFromCart() {
        System.out.print("Enter product ID to remove: ");
        int id = input.nextInt();
        try {
            cart.removeProduct(id);
        } catch (ProductNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        loadProducts();
        int choice;
        do {
            System.out.println("\n1. Display Products");
            System.out.println("2. Add Product to Cart");
            System.out.println("3. Remove Product");
            System.out.println("4. Display Shopping Cart");
            System.out.println("5. Generate Bill");
            System.out.println("6. Sort Products by Price");
            System.out.println("7. Exit\n");
            System.out.print("Enter your choice: ");
            choice = input.nextInt();

            switch (choice) {
                case 1: displayProducts();       break;
                case 2: addToCart();             break;
                case 3: removeFromCart();        break;
                case 4: cart.displayCart();      break;
                case 5: cart.generateBill();     break;
                case 6: sortProductsByPrice();   break;
                case 7: System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 7);
    }
}
