package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Users;

@Component
public class ShoppingCartApiFileDAO implements ShoppingCartDAO {

    HashMap<String, ShoppingCart> usernameToCartMap;
    ObjectMapper objectMapper; 
    String filename; 

    /**
     * Creates a Need File Data Access Object
     * 
     * @param filename Filename to read from and write to
     * @param objectMapper Provides JSON Object to/from Java Object serialization and deserialization
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    public ShoppingCartApiFileDAO(@Value("${carts.file}") String filename,ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load(); 
    }

    @Override
    public ShoppingCart getShoppingCart(String username) throws IOException {
        return usernameToCartMap.get(username);
    }

    @Override
    public ShoppingCart addItemToShoppingCart(String username, Need need) throws IOException {
        ShoppingCart ShoppingCart = getShoppingCart(username);
        if (ShoppingCart == null) {
            ShoppingCart = new ShoppingCart();
            usernameToCartMap.put(username, ShoppingCart);
        }
        if (need != null) {
            // Set the quantity to 1 when adding the item
            need.setCurrentQuantity(1);
            ShoppingCart.addItem(need);
            save();
        }
        return ShoppingCart;
    }
    

    @Override
    public ShoppingCart deleteItemFromShoppingCart(String username, Need need) throws IOException {
        ShoppingCart ShoppingCart = getShoppingCart(username);
        if (ShoppingCart == null){
            ShoppingCart = new ShoppingCart();
            usernameToCartMap.put(username, ShoppingCart);
        }
        if( need != null ){
            ShoppingCart.removeItem(need);
            save();
        }
        return ShoppingCart; 
    }

    @Override
    public ShoppingCart incrementItemInShoppingCart(String username, Need need) throws IOException {
        ShoppingCart ShoppingCart = getShoppingCart(username);
        if (ShoppingCart == null) {
            ShoppingCart = new ShoppingCart();
            usernameToCartMap.put(username, ShoppingCart);
        }
        if (need != null) {
            ShoppingCart.incrementItem(need, 1);
            save();
        }
        return ShoppingCart;
    }

    @Override
    public ShoppingCart decrementItemInShoppingCart(String username, Need need) throws IOException {
    ShoppingCart ShoppingCart = getShoppingCart(username);
    if (need != null) {
        ShoppingCart.decrementItem(need, 1);
        save();
    }
    return ShoppingCart;
    }


    private void load() throws IOException{
        TypeReference<HashMap<String,ShoppingCart>> typeRef = new TypeReference<HashMap<String,ShoppingCart>>() {};
        usernameToCartMap = objectMapper.readValue(new File(filename), typeRef);
    }

    private void save() throws IOException {
        objectMapper.writeValue(new File(filename),usernameToCartMap);
    }

}