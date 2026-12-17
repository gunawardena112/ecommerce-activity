package com.ecommerce.model;

/**
 * An electronics product: 10% discount, not refundable.
 *
 * <p>"Not refundable" is expressed by simply not implementing Refundable.</p>
 */
public class Electronics extends Product {

    private static final double DISCOUNT_RATE = 0.10;

    public Electronics(int productId, String productName, double price, int stockQuantity) {
        super(productId, productName, price, stockQuantity);
    }

    @Override
    public String getCategory() {
        return "Electronics";
    }

    @Override
    public double calculateDiscount() {
        return getPrice() * DISCOUNT_RATE;
    }
}
