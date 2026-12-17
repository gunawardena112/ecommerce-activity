package com.ecommerce.interfaces;

/**
 * A contract for anything that can be sold at a discount.
 */
public interface Discountable {

    /**
     * Calculates the discount for ONE unit.
     *
     * @return the amount of money to take off the price (not a percentage)
     */
    double calculateDiscount();
}
