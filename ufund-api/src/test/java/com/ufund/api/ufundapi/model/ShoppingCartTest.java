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
}
