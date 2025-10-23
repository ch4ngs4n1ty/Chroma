package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * Represents a user account within the Chroma / UFund API system.
 * <p>
 * Each {@code User} object stores essential account information including
 * username, email, password, and assigned role. Users can be regular participants
 * (e.g., donors, recipients) or system administrators.
 * </p>
 *
 * <h2>Example JSON</h2>
 * <pre>
 * {
 *   "id": "user-1001",
 *   "username": "quangh",
 *   "email": "quang@example.com",
 *   "password": "hashed_or_plain_password",
 *   "role": "HELPER"
 *   "shoppingCart"[]
 * </pre>
 *
 * <h2>Usage</h2>
 * <ul>
 *   <li>Serialized/deserialized automatically via Jackson.</li>
 *   <li>Used in authentication and authorization processes in the backend.</li>
 *   <li>Role-based access control may depend on {@code role} values (e.g., "user", "admin").</li>
 * </ul>
 */

/**
 * Represents a user account within the UFund API system.
 * Each User object contains essential information such as username, email,
 * password, and role. Users can be regular participants (e.g., donors, recipients)
 * or system administrators.
 * @author kf5601
 * @author qth9368
 */
public class User {

    /** Unique identifier for this user (e.g., "user-1001"). */
    @JsonProperty("id")
    private String id;

    /** Username used for login (must be unique). */
    @JsonProperty("username")
    private String username;

    /** Email address associated with this user (must be unique). */
    @JsonProperty("email")
    private String email;

    /** Encrypted or plain-text password (depending on system implementation). */
    @JsonProperty("password")
    private String password;

    /** Role assigned to this user (e.g., "HELPER", "ADMIN"). */
    @JsonProperty("role")
    private String role;

    /** Shopping cart associated with this user. */
    @JsonProperty("shoppingCart")
    private ShoppingCart shoppingCart;

    /**
     * Default no-argument constructor required for JSON deserialization.
     */
    public User() {}

    /**
     * Constructs a new {@code User} with the specified details.
     *
     * @param id        the unique identifier for this user
     * @param username  the user's chosen username
     * @param email     the user's email address
     * @param password  the user's password (hashed or plain text)
     * @param role      the user's assigned role (e.g., "user", "admin")
     */
    public User(String id, String username, String email, String password, String role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.shoppingCart = new ShoppingCart();
    }

    /** @return the unique ID of this user */
    public String getId() { return id; }

    /** @param id sets the unique ID for this user */
    public void setId(String id) { this.id = id; }

    /** @return the username associated with this user */
    public String getUsername() { return username; }

    /** @param username sets the username for this user */
    public void setUsername(String username) { this.username = username; }

    /** @return the email address associated with this user */
    public String getEmail() { return email; }

    /** @param email sets the email address for this user */
    public void setEmail(String email) { this.email = email; }

    /** @return the password of this user (should be stored securely) */
    public String getPassword() { return password; }

    /** @param password sets the password for this user (should be hashed before storage) */
    public void setPassword(String password) { this.password = password; }

    /** @return the assigned role of this user (e.g., "user", "admin") */
    public String getRole() { return role; }

    /** @param role sets the assigned role of this user */
    public void setRole(String role) { this.role = role; }

    /** @return the shopping cart associated with this user */
    public ShoppingCart getShoppingCart() { return shoppingCart; }

    /** @param shoppingCart sets the shopping cart for this user */
    public void setShoppingCart(ShoppingCart shoppingCart) { this.shoppingCart = shoppingCart; }

    /** @param item the item to add */
    public void addToShoppingCart(Need item) {
        shoppingCart.addItem(item);
    }

    /** @param item the item to remove */
    public void removeFromShoppingCart(Need item) {
        shoppingCart.removeItem(item);
    }
}