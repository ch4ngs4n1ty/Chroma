package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
    @JsonProperty("id")
    private String id;

    @JsonProperty("username")
    private String username;

    @JsonProperty("email")
    private String email;

    @JsonProperty("password")
    private String password;

    @JsonProperty("role")
    private String role;

    @JsonProperty("shoppingCart")
    private ShoppingCart shoppingCart;

    @JsonProperty("subscription_id")
    private String subscriptionId;

    public User() {}

    public User(String id, String username, String email, String password, String role) {
        this(id, username, email, password, role, null);
    }

    public User(String id, String username, String email, String password, String role, String subscriptionId) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.subscriptionId = subscriptionId;
        this.shoppingCart = new ShoppingCart();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public ShoppingCart getShoppingCart() {
        if (this.shoppingCart == null) this.shoppingCart = new ShoppingCart();
        return shoppingCart;
    }
    public void setShoppingCart(ShoppingCart shoppingCart) {
        this.shoppingCart = shoppingCart;
    }

    public void addToShoppingCart(Need item) {
        getShoppingCart().addItem(item);
    }

    public void removeFromShoppingCart(Need item) {
        getShoppingCart().removeItem(item);
    }

    public String getSubscriptionId() { return subscriptionId; }
    
    public void setSubscriptionId(String subscriptionId) { this.subscriptionId = subscriptionId; }

}
