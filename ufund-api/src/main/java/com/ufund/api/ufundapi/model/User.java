package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents an end user of the system, including account metadata and
 * an embedded {@link ShoppingCart}. The model is used for serialization
 * between the API and UI.
 */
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

    /** Default constructor for Jackson deserialization. */
    public User() {}

    /**
     * Convenience constructor without a subscription reference.
     */
    public User(String id, String username, String email, String password, String role) {
        this(id, username, email, password, role, null);
    }

    /**
     * Full constructor.
     * @param id unique identifier
     * @param username login name
     * @param email contact email
     * @param password raw or hashed password (hashing is handled elsewhere)
     * @param role authorization role (e.g., "user" or "admin")
     * @param subscriptionId optional subscription id
     */
    public User(String id, String username, String email, String password, String role, String subscriptionId) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.subscriptionId = subscriptionId;
        this.shoppingCart = new ShoppingCart();
    }

    /** Unique identifier for this user. */
    public String getId() { return id; }
    /** Sets the unique identifier for this user. */
    public void setId(String id) { this.id = id; }

    /** Login username; must be unique. */
    public String getUsername() { return username; }
    /** Sets the username. */
    public void setUsername(String username) { this.username = username; }

    /** Contact email; must be unique. */
    public String getEmail() { return email; }
    /** Sets the contact email. */
    public void setEmail(String email) { this.email = email; }

    /** Password (raw before submission; server should store a hash). */
    public String getPassword() { return password; }
    /** Sets the password. */
    public void setPassword(String password) { this.password = password; }

    /** Authorization role (e.g., user, admin). */
    public String getRole() { return role; }
    /** Sets the authorization role. */
    public void setRole(String role) { this.role = role; }

    /** Lazily ensures a non-null ShoppingCart and returns it. */
    public ShoppingCart getShoppingCart() {
        if (this.shoppingCart == null) this.shoppingCart = new ShoppingCart();
        return shoppingCart;
    }
    /** Replaces the shopping cart reference. */
    public void setShoppingCart(ShoppingCart shoppingCart) {
        this.shoppingCart = shoppingCart;
    }

    /** Adds an item to the user's cart. */
    public void addToShoppingCart(Need item) {
        getShoppingCart().addItem(item);
    }

    /** Removes an item from the user's cart. */
    public void removeFromShoppingCart(Need item) {
        getShoppingCart().removeItem(item);
    }

    /** Subscription id associated with this user, if any. */
    public String getSubscriptionId() { return subscriptionId; }
    
    /** Sets the subscription id reference. */
    public void setSubscriptionId(String subscriptionId) { this.subscriptionId = subscriptionId; }

}
