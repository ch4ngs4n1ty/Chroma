package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;

/**
 * Interface for Shopping Cart Data Access Object
 * 
 * @author kf5601
 * @author qth9368
 */
public interface ShoppingCartDAO {

    /**
     * Retrieves the shopping cart for the specified username
     * 
     * @param username The username of the shopping cart to retrieve
     * 
     * @return The shopping cart for the specified username
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    ShoppingCart getShoppingCart(String username) throws IOException;

    /**
     * Adds an item to the shopping cart for the specified username
     * 
     * @param username The username of the shopping cart to add the item to
     * @param need The need item to add to the shopping cart
     * 
     * @return The updated shopping cart for the specified username
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    ShoppingCart addItemToShoppingCart(String username, Need need) throws IOException;

    /**
     * Deletes an item from the shopping cart for the specified username
     * 
     * @param username The username of the shopping cart to delete the item from
     * @param need The need item to delete from the shopping cart
     * 
     * @return The updated shopping cart for the specified username
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    ShoppingCart deleteItemFromShoppingCart(String username, Need need) throws IOException;

    /**
     * Increments the quantity of an item in the shopping cart for the specified username
     * 
     * @param username The username of the shopping cart to increment the item in
     * @param need The need item to increment in the shopping cart
     * 
     * @return The updated shopping cart for the specified username
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    ShoppingCart incrementItemInShoppingCart(String username, Need need) throws IOException;

    /**
     * Decrements the quantity of an item in the shopping cart for the specified username
     * 
     * @param username The username of the shopping cart to decrement the item in
     * @param need The need item to decrement in the shopping cart
     * 
     * @return The updated shopping cart for the specified username
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    ShoppingCart decrementItemInShoppingCart(String username, Need need) throws IOException;
    
}