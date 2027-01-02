import java.math.BigDecimal;

/** A product sold in the shop. */
public class Product {
    private final String productId;
    private final String name;
    private final BigDecimal price;
    private int stockQuantity;

    /**
     * Creates a product.
     *
     * @param productId     unique product identifier
     * @param name          product name
     * @param price         unit price
     * @param stockQuantity units in stock
     */
    public Product(String productId, String name, BigDecimal price, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    /**
     * Returns the product name.
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the unit price.
     *
     * @return price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Describes the product.
     *
     * @return ID, name, price and stock
     */
    public String getDetails() {
        return productId + " " + name + " Rs. " + price + " (stock: " + stockQuantity + ")";
    }

    /**
     * Checks whether enough stock exists.
     *
     * @param quantity units wanted
     * @return true if the quantity is positive and in stock
     */
    public boolean checkAvailability(int quantity) {
        return quantity > 0 && quantity <= stockQuantity;
    }

    /**
     * Removes sold units from stock.
     *
     * @param quantity units sold
     * @throws IllegalStateException if there is not enough stock
     */
    void reduceStock(int quantity) {
        if (!checkAvailability(quantity)) {
            throw new IllegalStateException("Not enough stock for " + name);
        }
        stockQuantity -= quantity;
    }
}
