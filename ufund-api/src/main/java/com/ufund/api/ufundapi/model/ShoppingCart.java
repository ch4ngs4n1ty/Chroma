// com.ufund.api.ufundapi.model.ShoppingCart

package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Defines the class for ShoppingCart
 * @author kf5601
 * @author qth9368
 */
public class ShoppingCart {
    private ArrayList<Need> ShoppingCart;

    //constructor
    public ShoppingCart(){
        this.ShoppingCart = new ArrayList<>();
    }

    /**
     * Adds an item to the shopping cart. If an item with the same name is already
     * present, increments its quantity instead of creating a duplicate line.
     * @param item the Need to add (uses name as identity)
     */
    public void addItem(Need item){
        if (item == null || item.getName() == null) return;
        int addQty = item.getCurrentQuantity();
        if (addQty <= 0) addQty = 1;

        for (Need cartItem : ShoppingCart) {
            if (cartItem.getName().equals(item.getName())) {
                // Merge quantities
                cartItem.setCurrentQuantity(Math.max(0, cartItem.getCurrentQuantity()) + addQty);
                // If cost provided on the new item and missing on existing, adopt it
                if (cartItem.getCost() == 0 && item.getCost() != 0) {
                    cartItem.setCost(item.getCost());
                }
                // Optionally sync type/requiredQuantity if not set
                if (cartItem.getType() == null && item.getType() != null) {
                    cartItem.setType(item.getType());
                }
                if (cartItem.getRequiredQuantity() == 0 && item.getRequiredQuantity() != 0) {
                    cartItem.setRequiredQuantity(item.getRequiredQuantity());
                }
                // Carry over bundleId if incoming item indicates it and existing is unset
                try {
                    // Method exists after adding bundleId to Need
                    String incomingBundle = item.getBundleId();
                    String existingBundle = cartItem.getBundleId();
                    if (existingBundle == null && incomingBundle != null) {
                        cartItem.setBundleId(incomingBundle);
                    }
                } catch (Exception ignored) {
                    // Safe-guard: if older Need class without bundleId methods, ignore
                }
                return;
            }
        }

        // If no existing line found, ensure a positive quantity and add new line
        item.setCurrentQuantity(addQty);
        this.ShoppingCart.add(item);
    }

    /**
     * increments the quantity of an item in the shopping cart
     * @param item
     * @param quantity
     */
    public void incrementItem(Need item, int quantity) {
        for (Need cartItem : ShoppingCart) {
            if (cartItem.getName().equals(item.getName())) {
                cartItem.setCurrentQuantity(cartItem.getCurrentQuantity() + quantity);
                return;
            }
        }
    }

    /**
     * decrements the quantity of an item in the shopping cart
     * @param item
     * @param quantity
     */
    public void decrementItem(Need item, int quantity) {
        for (Need cartItem : ShoppingCart) {
            if (cartItem.getName().equals(item.getName())) {
                int newQuantity = cartItem.getCurrentQuantity() - quantity;
                if (newQuantity <= 0) {
                    ShoppingCart.remove(cartItem);
                } else {
                    cartItem.setCurrentQuantity(newQuantity);
                }
                return;
            }
        }
    }

    /**
     * removes an item from the shopping cart
     * @param item
     */
    public void removeItem(Need item) {
        Iterator<Need> iterator = ShoppingCart.iterator();
        while (iterator.hasNext()) {
            Need cartItem = iterator.next();
            if (cartItem.getName().equals(item.getName())) {
                iterator.remove();
                return;
            }
        }
    }


    /** Existing getter used across your code; Jackson uses this for serialization */
    public Need[] getItemsInShoppingCart(){
        Need[] list = new Need[this.ShoppingCart.size()];
        list = this.ShoppingCart.toArray(list);
        return list;
    }

    /** NEW: Setter so Jackson can deserialize "itemsInShoppingCart" from JSON */
    @JsonProperty("itemsInShoppingCart")
    public void setItemsInShoppingCart(List<Need> items) {
        this.ShoppingCart = new ArrayList<>();
        if (items != null) this.ShoppingCart.addAll(items);
    }
}
