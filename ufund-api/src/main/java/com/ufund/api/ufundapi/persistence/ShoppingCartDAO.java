package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;

public interface ShoppingCartDAO {

    ShoppingCart getShoppingCart(String username) throws IOException;

    ShoppingCart addItemToShoppingCart(String username, Need need) throws IOException;

    ShoppingCart deleteItemFromShoppingCart(String username, Need need) throws IOException;

    ShoppingCart incrementItemInShoppingCart(String username, Need need) throws IOException;

    ShoppingCart decrementItemInShoppingCart(String username, Need need) throws IOException;
    
}