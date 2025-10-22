package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.Iterator;


public class ShoppingCart {
    private ArrayList<Need> ShoppingCart;

    public ShoppingCart(){
        this.ShoppingCart = new ArrayList<Need>();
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
    
    

    public Need[] getItemsInShoppingCart(){
        Need[] list = new Need[this.ShoppingCart.size()];
        list = this.ShoppingCart.toArray(list);
        return list;
    }
}