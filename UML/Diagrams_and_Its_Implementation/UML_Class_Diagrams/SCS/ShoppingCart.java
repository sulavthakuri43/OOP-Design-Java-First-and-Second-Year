import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** A cart holding products and their quantities. */
public class ShoppingCart {
    private final Map<Product, Integer> cartItems = new LinkedHashMap<>();
    private BigDecimal totalPrice = BigDecimal.ZERO;

    /** Creates an empty cart. */
    public ShoppingCart() {}

    /**
     * Adds units of a product.
     *
     * @param product  product to add
     * @param quantity units to add
     * @throws IllegalArgumentException if the quantity is not positive or exceeds stock
     */
    public void addProduct(Product product, int quantity) {
        int wanted = cartItems.getOrDefault(product, 0) + quantity;
        if (quantity <= 0 || !product.checkAvailability(wanted)) {
            throw new IllegalArgumentException("Invalid quantity for " + product.getName());
        }
        cartItems.put(product, wanted);
        calculateTotalPrice();
    }

    /**
     * Removes a product entirely.
     *
     * @param product product to remove
     */
    public void removeProduct(Product product) {
        cartItems.remove(product);
        calculateTotalPrice();
    }

    /**
     * Recalculates the total.
     *
     * @return total price of all items
     */
    public BigDecimal calculateTotalPrice() {
        totalPrice = BigDecimal.ZERO;
        cartItems.forEach((p, q) ->
                totalPrice = totalPrice.add(p.getPrice().multiply(BigDecimal.valueOf(q))));
        return totalPrice;
    }

    /** Prints each item and the total. */
    public void viewCartItems() {
        cartItems.forEach((p, q) -> System.out.println(p.getName() + " x " + q));
        System.out.println("Total: Rs. " + totalPrice);
    }

    /**
     * Buys everything in the cart, reduces stock and empties the cart.
     * Stock is checked for all items before any is changed.
     *
     * @return amount charged
     * @throws IllegalStateException if the cart is empty or stock is short
     */
    BigDecimal purchase() {
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        cartItems.forEach((p, q) -> {
            if (!p.checkAvailability(q)) {
                throw new IllegalStateException("Not enough stock for " + p.getName());
            }
        });
        BigDecimal amount = calculateTotalPrice();
        cartItems.forEach(Product::reduceStock);
        cartItems.clear();
        calculateTotalPrice();
        return amount;
    }
}
