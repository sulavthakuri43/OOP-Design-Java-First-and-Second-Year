import java.math.BigDecimal;
import java.util.List;

/** Demonstrates the shopping cart system. */
public class Main {
    /** Creates the demo class. */
    public Main() {}

    /**
     * Runs the demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Product laptop = new Product("PR1", "Laptop", new BigDecimal("85000"), 5);
        Product mouse = new Product("PR2", "Mouse", new BigDecimal("800"), 20);
        Customer customer = new Customer("C001", "Ram", "ram@example.com", "demo123");

        customer.register();
        System.out.println("Login: " + customer.login("ram@example.com", "demo123"));
        customer.viewProducts(List.of(laptop, mouse));

        customer.addToCart(laptop, 1);
        customer.addToCart(mouse, 2);
        customer.getCart().viewCartItems();
        customer.getCart().removeProduct(laptop);
        customer.getCart().viewCartItems();

        System.out.println("Paid: Rs. " + customer.checkout());
        System.out.println(mouse.getDetails());
    }
}
