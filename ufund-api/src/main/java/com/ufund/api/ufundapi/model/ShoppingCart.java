// com.ufund.api.ufundapi.model.ShoppingCart

package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ShoppingCart {
    private ArrayList<Need> ShoppingCart;

    public ShoppingCart(){
        this.ShoppingCart = new ArrayList<>();
    }

    public void addItem(Need item){
        this.ShoppingCart.add(item);
    }

    public void incrementItem(Need item, int quantity) {
        for (Need cartItem : ShoppingCart) {
            if (cartItem.getName().equals(item.getName())) {
                cartItem.setCurrentQuantity(cartItem.getCurrentQuantity() + quantity);
                return;
            }
        }
    }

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
