import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** A customer who owns one shopping cart. */
public class Customer {
    private final String customerId;
    private final String name;
    private final String email;
    private final String password;
    private final ShoppingCart cart = new ShoppingCart();
    private boolean registered;
    private boolean loggedIn;

    /**
     * Creates a customer. The password is kept in memory as given,
     * which is acceptable for coursework but not for a real system.
     *
     * @param customerId unique customer identifier
     * @param name       customer name
     * @param email      email used to log in
     * @param password   password used to log in
     */
    public Customer(String customerId, String name, String email, String password) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    /** Creates the customer's account. */
    public void register() {
        registered = true;
        System.out.println("Registered " + name + " (" + customerId + ")");
    }

    /**
     * Logs the customer in.
     *
     * @param email    email entered
     * @param password password entered
     * @return true if the account exists and the details match
     */
    public boolean login(String email, String password) {
        loggedIn = registered && Objects.equals(this.email, email)
                && Objects.equals(this.password, password);
        return loggedIn;
    }

    /**
     * Prints the products on sale.
     *
     * @param products product list
     */
    public void viewProducts(List<Product> products) {
        products.forEach(p -> System.out.println(p.getDetails()));
    }

    /**
     * Adds a product to the cart.
     *
     * @param product  product to add
     * @param quantity units to add
     * @throws IllegalStateException if not logged in
     */
    public void addToCart(Product product, int quantity) {
        requireLogin();
        cart.addProduct(product, quantity);
    }

    /**
     * Returns the cart, for viewing or removing items.
     *
     * @return this customer's cart
     */
    public ShoppingCart getCart() {
        return cart;
    }

    /**
     * Buys the items in the cart.
     *
     * @return amount charged
     * @throws IllegalStateException if not logged in, the cart is empty or stock is short
     */
    public BigDecimal checkout() {
        requireLogin();
        return cart.purchase();
    }

    private void requireLogin() {
        if (!loggedIn) {
            throw new IllegalStateException("Please log in first");
        }
    }
}
