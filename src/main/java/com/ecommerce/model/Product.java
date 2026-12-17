package com.ecommerce.model;

import com.ecommerce.interfaces.Discountable;

/**
 * The common parent of everything the shop sells.
 *
 * <p>The class is abstract because a plain "product" does not exist in the shop: every
 * real product is a grocery item, an electronic item or a clothing item. Shared data and
 * behaviour live here once, and each child class fills in the parts that differ.</p>
 */
public abstract class Product implements Discountable {

    // Encapsulation: the fields are private, and final because nothing changes them later.
    private final int productId;
    private final String productName;
    private final double price;
    private final int stockQuantity;

    /**
     * Validates and stores the product details, so an invalid product can never exist.
     *
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Product(int productId, String productName, double price, int stockQuantity) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Product ID must be greater than zero, but was " + productId + ".");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be empty.");
        }
        // isFinite also rejects the special double values NaN and Infinity.
        if (price < 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Price must be zero or more, but was " + price + ".");
        }
        if (stockQuantity <= 0) {
            throw new IllegalArgumentException("Stock quantity must be greater than zero, but was " + stockQuantity + ".");
        }

        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * @return the category name, supplied by each child class
     */
    public abstract String getCategory();

    /**
     * Comes from {@link Discountable}. It stays abstract here, so the compiler forces
     * every child class to provide its own discount rule.
     */
    @Override
    public abstract double calculateDiscount();

    /**
     * Final Price = Original Price - Discount Amount.
     *
     * <p>Polymorphism: Java calls the child's version of calculateDiscount(), so this one
     * method is correct for every category.</p>
     */
    public double getFinalPrice() {
        return price - calculateDiscount();
    }

    /**
     * Prints the product details on one line.
     */
    public void displayProduct() {
        System.out.printf("ID: %d | %-10s | %-11s | Price: %,.2f | Discount: %,.2f | Final: %,.2f | Stock: %d%n",
                productId, productName, getCategory(), price, calculateDiscount(), getFinalPrice(), stockQuantity);
    }
}
