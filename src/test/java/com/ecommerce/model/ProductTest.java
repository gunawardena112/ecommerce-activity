package com.ecommerce.model;

import com.ecommerce.interfaces.Refundable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    // Doubles can have tiny rounding errors, so they are compared with a tolerance.
    private static final double DELTA = 0.001;

    private final Product rice = new Grocery(101, "Rice 5KG", 2500, 100);
    private final Product laptop = new Electronics(102, "HP Laptop", 250000, 10);
    private final Product tShirt = new Clothing(103, "T-Shirt", 3000, 50);

    @Test
    void groceryGetsFivePercentDiscount() {
        assertEquals(125.0, rice.calculateDiscount(), DELTA);
        assertEquals(2375.0, rice.getFinalPrice(), DELTA);
    }

    @Test
    void electronicsGetsTenPercentDiscount() {
        assertEquals(25000.0, laptop.calculateDiscount(), DELTA);
        assertEquals(225000.0, laptop.getFinalPrice(), DELTA);
    }

    @Test
    void clothingGetsFifteenPercentDiscount() {
        assertEquals(450.0, tShirt.calculateDiscount(), DELTA);
        assertEquals(2550.0, tShirt.getFinalPrice(), DELTA);
    }

    @Test
    void eachProductReportsItsOwnCategory() {
        assertEquals("Grocery", rice.getCategory());
        assertEquals("Electronics", laptop.getCategory());
        assertEquals("Clothing", tShirt.getCategory());
    }

    @Test
    void clothingIsRefundable() {
        Refundable refundable = assertInstanceOf(Refundable.class, tShirt);
        assertTrue(refundable.isRefundable());
        assertDoesNotThrow(refundable::processRefund);
    }

    @Test
    void groceryAndElectronicsAreNotRefundable() {
        assertFalse(rice instanceof Refundable);
        assertFalse(laptop instanceof Refundable);
    }

    @Test
    void invalidProductDetailsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Grocery(0, "Rice", 100, 1));
        assertThrows(IllegalArgumentException.class, () -> new Grocery(1, null, 100, 1));
        assertThrows(IllegalArgumentException.class, () -> new Grocery(1, " ", 100, 1));
        assertThrows(IllegalArgumentException.class, () -> new Grocery(1, "Rice", -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Grocery(1, "Rice", Double.NaN, 1));
        assertThrows(IllegalArgumentException.class, () -> new Grocery(1, "Rice", 100, 0));
        assertThrows(IllegalArgumentException.class, () -> new Grocery(1, "Rice", 100, -5));
    }
}
