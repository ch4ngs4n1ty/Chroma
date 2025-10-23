package com.ufund.api.ufundapi.model;


import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;


import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;


@Tag("Model-tier")
public class ShoppingCartTest {


    @Test
    public void testaddItem(){
        ShoppingCart shoppingCart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        shoppingCart.addItem(item);
        assertEquals(item, shoppingCart.getItemsInShoppingCart()[0]);


    }


    @Test
    public void testincrementItem(){
        ShoppingCart shoppingCart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        shoppingCart.addItem(item);
        shoppingCart.incrementItem(item, 5);
        assertEquals(15 , item.getCurrentQuantity());


    }


    @Test
    public void testdecrementItem(){
        ShoppingCart shoppingCart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        shoppingCart.addItem(item);
        shoppingCart.decrementItem(item, 5);
        assertEquals(5 , item.getCurrentQuantity());
    }
    @Test
    public void testdecrementItemRemove(){
        ShoppingCart shoppingCart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 5, 20, "Type1");
        shoppingCart.addItem(item);
        shoppingCart.decrementItem(item, 5);
        assertEquals(0 , shoppingCart.getItemsInShoppingCart().length);
    }


    @Test
    public void testremoveItem(){
        ShoppingCart shoppingCart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        shoppingCart.addItem(item);
        assertEquals(1, shoppingCart.getItemsInShoppingCart().length);
        shoppingCart.removeItem(item);
        assertEquals(0, shoppingCart.getItemsInShoppingCart().length);
    }


    @Test
    public void testgetItemsInShoppingCart() throws Exception{
        ShoppingCart shoppingCart = new ShoppingCart();
        Need item = new Need("Item1", 5.0, 10, 20, "Type1");
        Need item2 = new Need("Item2", 7.5, 15, 25, "Type2");
        shoppingCart.addItem(item2);
        shoppingCart.addItem(item);
        assertEquals(2, shoppingCart.getItemsInShoppingCart().length);
        assertArrayEquals(new Need[] { item2, item }, shoppingCart.getItemsInShoppingCart());
    }
}