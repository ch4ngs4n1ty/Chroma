package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("Model-tier")
public class ShoppingCartTest {

    @Test
    public void testAddItem() {
        ShoppingCart cart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        cart.addItem(item);
        assertEquals(1, cart.getItemsInShoppingCart().length);
        assertEquals(item, cart.getItemsInShoppingCart()[0]);
    }

    @Test
    public void testIncrementItemExisting() {
        ShoppingCart cart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        cart.addItem(item);
        cart.incrementItem(item, 5);
        assertEquals(15, item.getCurrentQuantity());
    }

    @Test
    public void testIncrementItemNonexistent() {
        ShoppingCart cart = new ShoppingCart();
        Need existing = new Need("Item1", 5.0, 10, 20, "Type1");
        Need target = new Need("Missing", 1.0, 2, 3, "TypeX");
        cart.addItem(existing);
        cart.incrementItem(target, 3);
        assertEquals(10, existing.getCurrentQuantity());
        assertEquals(1, cart.getItemsInShoppingCart().length);
    }

    @Test
    public void testDecrementItemReduce() {
        ShoppingCart cart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        cart.addItem(item);
        cart.decrementItem(item, 4);
        assertEquals(6, item.getCurrentQuantity());
        assertEquals(1, cart.getItemsInShoppingCart().length);
    }

    @Test
    public void testDecrementItemRemoveAtZero() {
        ShoppingCart cart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 5, 20, "Type1");
        cart.addItem(item);
        cart.decrementItem(item, 5);
        assertEquals(0, cart.getItemsInShoppingCart().length);
    }

    @Test
    public void testDecrementItemRemoveBelowZero() {
        ShoppingCart cart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 3, 20, "Type1");
        cart.addItem(item);
        cart.decrementItem(item, 5);
        assertEquals(0, cart.getItemsInShoppingCart().length);
    }

    @Test
    public void testRemoveItemExisting() {
        ShoppingCart cart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        cart.addItem(item);
        cart.removeItem(item);
        assertEquals(0, cart.getItemsInShoppingCart().length);
    }

    @Test
    public void testRemoveItemNonexistent() {
        ShoppingCart cart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        Need other = new Need("Other", 2.0, 1, 2, "Type2");
        cart.addItem(item);
        cart.removeItem(other);
        assertEquals(1, cart.getItemsInShoppingCart().length);
        assertEquals(item, cart.getItemsInShoppingCart()[0]);
    }

    @Test
    public void testGetItemsInShoppingCartOrder() {
        ShoppingCart cart = new ShoppingCart();
        Need a = new Need("A", 1.0, 1, 2, "T");
        Need b = new Need("B", 2.0, 2, 3, "T");
        cart.addItem(a);
        cart.addItem(b);
        assertArrayEquals(new Need[]{a, b}, cart.getItemsInShoppingCart());
    }

    @Test
    public void testSetItemsInShoppingCart() {
        ShoppingCart cart = new ShoppingCart();
        Need a = new Need("A", 1.0, 1, 2, "T");
        Need b = new Need("B", 2.0, 2, 3, "T");
        List<Need> items = Arrays.asList(a, b);
        cart.setItemsInShoppingCart(items);
        assertArrayEquals(new Need[]{a, b}, cart.getItemsInShoppingCart());
    }

    @Test
    public void testSetItemsInShoppingCartNull() {
        ShoppingCart cart = new ShoppingCart();
        cart.setItemsInShoppingCart(null);
        assertEquals(0, cart.getItemsInShoppingCart().length);
    }

    @Test
    public void testAddItem_MergeQuantity_DefaultIncomingToOne() {
        ShoppingCart cart = new ShoppingCart();
        Need base = new Need("Router", 0.0, 2, 0, null);
        cart.addItem(base);

        // Merge with positive incoming quantity
        Need inc = new Need("Router", 0.0, 3, 0, null);
        cart.addItem(inc);
        assertEquals(5, base.getCurrentQuantity());

        // Merge with non-positive incoming quantity -> defaults to +1
        Need incZero = new Need("Router", 0.0, 0, 0, null);
        cart.addItem(incZero);
        assertEquals(6, base.getCurrentQuantity());

        Need incNeg = new Need("Router", 0.0, -7, 0, null);
        cart.addItem(incNeg);
        assertEquals(7, base.getCurrentQuantity());
    }

    @Test
    public void testAddItem_AdoptsMissingCostTypeRequiredAndBundle() {
        ShoppingCart cart = new ShoppingCart();
        // Existing line has missing fields: cost=0, type=null, required=0, bundleId=null
        Need existing = new Need("Switch", 0.0, 2, 0, null);
        cart.addItem(existing);

        Need incoming = new Need("Switch", 12.34, 3, 50, "hardware");
        incoming.setBundleId("BUNDLE-1");
        cart.addItem(incoming);

        assertEquals(5, existing.getCurrentQuantity());
        assertEquals(12.34, existing.getCost(), 0.0001);
        assertEquals("hardware", existing.getType());
        assertEquals(50, existing.getRequiredQuantity());
        assertEquals("BUNDLE-1", existing.getBundleId());
    }

    @Test
    public void testAddItem_DoesNotOverwritePreexistingFields() {
        ShoppingCart cart = new ShoppingCart();
        Need existing = new Need("Modem", 9.99, 4, 10, "oldType");
        existing.setBundleId("EXISTING");
        cart.addItem(existing);

        Need incoming = new Need("Modem", 42.0, 2, 99, "newType");
        incoming.setBundleId("NEW-ONE");
        cart.addItem(incoming);

        // Quantity merges
        assertEquals(6, existing.getCurrentQuantity());
        // Fields remain unchanged because existing has values set
        assertEquals(9.99, existing.getCost(), 0.0001);
        assertEquals("oldType", existing.getType());
        assertEquals(10, existing.getRequiredQuantity());
        assertEquals("EXISTING", existing.getBundleId());
    }

    @Test
    public void testAddItem_ClampNegativeExistingQuantityBeforeMerge() {
        ShoppingCart cart = new ShoppingCart();
        Need existing = new Need("AP", 5.0, 1, 0, "hw");
        cart.addItem(existing);
        // Simulate corrupted negative quantity already in cart
        existing.setCurrentQuantity(-5);

        Need incoming = new Need("AP", 0.0, 2, 0, null);
        cart.addItem(incoming);

        // Math.max(0, -5) + 2 => 2
        assertEquals(2, existing.getCurrentQuantity());
    }
}
