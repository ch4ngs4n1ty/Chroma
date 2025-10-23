package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class UserTest {

    @Test
    void ctor_initializesFieldsAndCart() {
        User u = new User("u1", "alice", "a@example.com", "secret", "HELPER");
        assertEquals("u1", u.getId());
        assertEquals("alice", u.getUsername());
        assertEquals("a@example.com", u.getEmail());
        assertEquals("secret", u.getPassword());
        assertEquals("HELPER", u.getRole());
        assertNotNull(u.getShoppingCart());
        assertEquals(0, u.getShoppingCart().getItemsInShoppingCart().length);
    }


    @Test
    void addToShoppingCart_addsItem() {
        User u = new User("u1", "alice", "a@example.com", "secret", "HELPER");
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        u.addToShoppingCart(item);
        assertEquals(1, u.getShoppingCart().getItemsInShoppingCart().length);
        assertEquals(item, u.getShoppingCart().getItemsInShoppingCart()[0]);
    }

    @Test
    void removeFromShoppingCart_removesItem() {
        User u = new User("u1", "alice", "a@example.com", "secret", "HELPER");
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        u.addToShoppingCart(item);
        assertEquals(1, u.getShoppingCart().getItemsInShoppingCart().length);
        u.removeFromShoppingCart(item);
        assertEquals(0, u.getShoppingCart().getItemsInShoppingCart().length);
    }

    @Test
    void setShoppingCart_replacesCartReference() {
        User u = new User("u1", "alice", "a@example.com", "secret", "HELPER");
        ShoppingCart c1 = new ShoppingCart();
        ShoppingCart c2 = new ShoppingCart();
        u.setShoppingCart(c1);
        assertSame(c1, u.getShoppingCart());
        u.setShoppingCart(c2);
        assertSame(c2, u.getShoppingCart());
    }

    @Test
    void multipleItems_addAndRemove_independent() {
        User u = new User("u1", "alice", "a@example.com", "secret", "HELPER");
        Need a = new Need("A", 1.0, 1, 2, "t");
        Need b = new Need("B", 2.0, 1, 2, "t");
        u.addToShoppingCart(a);
        u.addToShoppingCart(b);
        assertEquals(2, u.getShoppingCart().getItemsInShoppingCart().length);
        u.removeFromShoppingCart(a);
        assertEquals(1, u.getShoppingCart().getItemsInShoppingCart().length);
        assertEquals(b, u.getShoppingCart().getItemsInShoppingCart()[0]);
    }
}
