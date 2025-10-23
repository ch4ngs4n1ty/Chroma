package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;

/**
 * Implements the functionality for JSON file-based persistence for Shopping Carts
 *
 * {@literal @}Component Spring annotation instantiates a single instance of this
 * class and injects the instance into other classes as needed
 * @author qth9368
 * @author kf5601
 */
@Component
public class ShoppingCartApiFileDAO implements ShoppingCartDAO {

    private HashMap<String, ShoppingCart> usernameToCartMap;
    private final ObjectMapper objectMapper;
    private final String filename;

    //constructor
    public ShoppingCartApiFileDAO(@Value("${carts.file:data/carts.json}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ShoppingCart getShoppingCart(String username) throws IOException {
        // Always return a cart (never null) for convenience
        ShoppingCart cart = usernameToCartMap.get(username);
        if (cart == null) {
            cart = new ShoppingCart();
            usernameToCartMap.put(username, cart);
            save();
        }
        return cart;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ShoppingCart addItemToShoppingCart(String username, Need need) throws IOException {
        ShoppingCart cart = getShoppingCart(username); // now never null
        if (need != null) {
            // If item already exists, increment instead of duplicating
            boolean matched = false;
            for (Need n : cart.getItemsInShoppingCart()) {
                if (n.getName().equals(need.getName())) {
                    n.setCurrentQuantity(n.getCurrentQuantity() + Math.max(1, need.getCurrentQuantity()));
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                need.setCurrentQuantity(Math.max(1, need.getCurrentQuantity()));
                cart.addItem(need);
            }
            save();
        }
        return cart;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ShoppingCart deleteItemFromShoppingCart(String username, Need need) throws IOException {
        ShoppingCart cart = getShoppingCart(username);
        if (need != null) {
            cart.removeItem(need);
            save();
        }
        return cart;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ShoppingCart incrementItemInShoppingCart(String username, Need need) throws IOException {
        ShoppingCart cart = getShoppingCart(username);
        if (need != null) {
            cart.incrementItem(need, 1);
            save();
        }
        return cart;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ShoppingCart decrementItemInShoppingCart(String username, Need need) throws IOException {
        ShoppingCart cart = getShoppingCart(username);
        if (need != null) {
            cart.decrementItem(need, 1);
            save();
        }
        return cart;
    }

    /** Create parent directories if needed */
    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    /** Load the JSON file contents into memory */
    private void load() throws IOException {
        Path path = Paths.get(filename);
        if (Files.exists(path) && Files.size(path) > 0) {
            try (InputStream is = Files.newInputStream(path)) {
                // Expect a JSON object: { "username": { ...cart... }, ... }
                TypeReference<HashMap<String, ShoppingCart>> typeRef =
                        new TypeReference<HashMap<String, ShoppingCart>>() {};
                usernameToCartMap = objectMapper.readValue(is, typeRef);
            }
        } else {
            usernameToCartMap = new HashMap<>();
            ensureParentDirectoryExists(path);
            save(); // writes {}
        }
    }

    /** Save the in-memory map to the JSON file */
    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        try (OutputStream os = Files.newOutputStream(
                path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, usernameToCartMap);
        }
    }
}
