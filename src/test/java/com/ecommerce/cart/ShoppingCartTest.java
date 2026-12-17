package com.ecommerce.cart;

import com.ecommerce.model.Clothing;
import com.ecommerce.model.Electronics;
import com.ecommerce.model.Grocery;
import com.ecommerce.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShoppingCartTest {

    private static final double DELTA = 0.001;

    private Product rice;
    private Product laptop;
    private Product tShirt;
    private ShoppingCart cart;

    // Runs before every test, so each test starts with a fresh, empty cart.
    @BeforeEach
    void setUp() {
        rice = new Grocery(101, "Rice 5KG", 2500, 100);
        laptop = new Electronics(102, "HP Laptop", 250000, 10);
        tShirt = new Clothing(103, "T-Shirt", 3000, 50);
        cart = new ShoppingCart();
    }

    @Test
    void newCartIsEmpty() {
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalItems());
        assertEquals(0.0, cart.calculateTotal(), DELTA);
    }

    @Test
    void emptyCartHasNothingToUpdateOrRemove() {
        assertThrows(IllegalStateException.class, () -> cart.updateQuantity(101, 1));
        assertFalse(cart.removeItem(101));
    }

    @Test
    void differentProductsGetSeparateCartItems() {
        cart.addItem(rice, 2);
        cart.addItem(laptop, 1);
        cart.addItem(tShirt, 3);

        assertEquals(3, cart.getCartItems().size());
        assertEquals(6, cart.getTotalItems());
    }

    @Test
    void addingSameProductTwiceIncreasesQuantity() {
        cart.addItem(rice, 2);
        cart.addItem(rice, 3);

        assertEquals(1, cart.getCartItems().size());
        assertEquals(5, cart.getCartItems().get(0).getQuantity());
    }

    @Test
    void addingToCartDoesNotChangeProductStock() {
        cart.addItem(tShirt, 3);

        assertEquals(50, tShirt.getStockQuantity());
    }

    @Test
    void addingInvalidProductOrQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(null, 1));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(rice, 0));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(rice, -1));
        assertTrue(cart.isEmpty());
    }

    @Test
    void addingNegativeQuantityToExistingItemIsRejected() {
        cart.addItem(rice, 3);

        assertThrows(IllegalArgumentException.class, () -> cart.addItem(rice, -1));
        assertEquals(3, cart.getTotalItems());
    }

    @Test
    void addingMoreThanStockIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(laptop, 11));
        assertTrue(cart.isEmpty());
    }

    @Test
    void addingAgainCannotExceedStock() {
        cart.addItem(laptop, 8);

        assertThrows(IllegalArgumentException.class, () -> cart.addItem(laptop, 3));
        // So large that a plain 8 + quantity would overflow to a negative number.
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(laptop, Integer.MAX_VALUE));
        assertEquals(8, cart.getTotalItems());

        cart.addItem(laptop, 2); // exactly all of the stock is allowed
        assertEquals(10, cart.getTotalItems());
    }

    @Test
    void removeItemRemovesOnlyThatProduct() {
        cart.addItem(rice, 2);
        cart.addItem(laptop, 1);

        assertTrue(cart.removeItem(102));
        assertEquals(1, cart.getCartItems().size());
        assertEquals(101, cart.getCartItems().get(0).getProduct().getProductId());
    }

    @Test
    void removingUnknownProductLeavesCartUnchanged() {
        cart.addItem(rice, 2);

        assertFalse(cart.removeItem(999));
        assertThrows(IllegalArgumentException.class, () -> cart.removeItem(0));
        assertEquals(2, cart.getTotalItems());
    }

    @Test
    void updateQuantityReplacesQuantity() {
        cart.addItem(tShirt, 3);
        cart.updateQuantity(103, 5);

        assertEquals(5, cart.getTotalItems());
    }

    @Test
    void invalidQuantityUpdatesAreRejected() {
        cart.addItem(tShirt, 3);

        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(103, 0));
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(103, -2));
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(103, 51));
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(999, 1));
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(-1, 1));
        assertEquals(3, cart.getTotalItems());
    }

    @Test
    void totalIncludesDiscounts() {
        cart.addItem(rice, 2);    // 2 x   2,375 =   4,750
        cart.addItem(laptop, 1);  // 1 x 225,000 = 225,000
        cart.addItem(tShirt, 3);  // 3 x   2,550 =   7,650

        assertEquals(7650.0, cart.getCartItems().get(2).calculateSubtotal(), DELTA);
        assertEquals(237400.0, cart.calculateTotal(), DELTA);
    }

    @Test
    void clearCartRemovesEverything() {
        cart.addItem(rice, 2);
        cart.addItem(tShirt, 1);
        cart.clearCart();

        assertTrue(cart.isEmpty());
        assertEquals(0.0, cart.calculateTotal(), DELTA);
    }

    @Test
    void cartItemsCannotBeChangedFromOutside() {
        cart.addItem(rice, 2);

        assertThrows(UnsupportedOperationException.class, () -> cart.getCartItems().clear());
    }
}
