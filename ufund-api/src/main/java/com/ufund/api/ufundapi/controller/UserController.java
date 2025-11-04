package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Subscription;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.SubscriptionDAO;
import com.ufund.api.ufundapi.persistence.UserDAO;

/**
 * REST controller that handles HTTP requests related to {@link User} resources.
 * <p>
 * Provides CRUD operations for user accounts, along with validation logic to:
 * <ul>
 *   <li>Reserve the username {@code admin}</li>
 *   <li>Ensure that usernames and emails are unique (case-insensitive)</li>
 * </ul>
 * </p>
 *
 * <h2>Supported Endpoints</h2>
 * <ul>
 *   <li>GET /users — Retrieve all users</li>
 *   <li>GET /users/{id} — Retrieve a user by ID</li>
 *   <li>GET /users/search?q=term — Search users by name or email</li>
 *   <li>POST /users — Create a new user (with validation)</li>
 *   <li>PATCH /users/{id} — Partially update user information</li>
 *   <li>PUT /users/{id} — Fully update an existing user</li>
 *   <li>DELETE /users/{id} — Delete a user by ID</li>
 * </ul>
 *
 * <h2>Validation Rules</h2>
 * <ul>
 *   <li>Usernames and emails are unique (case-insensitive).</li>
 *   <li>The username {@code admin} is reserved and cannot be created or updated.</li>
 * </ul>
 *
 * <h2>HTTP Status Codes</h2>
 * <ul>
 *   <li>200 OK — Successful retrieval or update</li>
 *   <li>201 CREATED — User created successfully</li>
 *   <li>204 NO CONTENT — User deleted successfully</li>
 *   <li>404 NOT FOUND — User not found</li>
 *   <li>409 CONFLICT — Username or email already in use / reserved username</li>
 *   <li>500 INTERNAL SERVER ERROR — I/O or persistence error</li>
 * </ul>
 */

/**
 * Controller for handling User-related API requests
 * Provides endpoints for CRUD operations on User objects
 * @author kf5601
 * @author qth9368
 */
@CrossOrigin(origins = {"http://localhost:4200","http://localhost:4000"})
@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger LOG = Logger.getLogger(UserController.class.getName());
    private final UserDAO userDao;
    private final SubscriptionDAO subscriptionDao;


    @Autowired
    public UserController(UserDAO userDao, SubscriptionDAO subscriptionDao) {
        this.userDao = userDao;
        this.subscriptionDao = subscriptionDao;
    }

    /**
     * Constructs a {@code UserController} with the specified DAO dependency.
     *
     * @param userDao the {@link UserDAO} used for user persistence
     */
    public UserController(UserDAO userDao) {
        this.userDao = userDao;
        this.subscriptionDao = null;
    }

    /**
     * Retrieves all existing {@link User} objects.
     *
     * @return HTTP 200 with a list of users, or 500 on server error
     */
    @GetMapping("")
    public ResponseEntity<User[]> list() {
        try {
            return new ResponseEntity<>(userDao.getUsers(), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves a specific {@link User} by ID.
     *
     * @param id the ID of the user to retrieve
     * @return HTTP 200 with the user if found, 404 if not found, or 500 on error
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable String id) {
        try {
            User u = userDao.getUser(id);
            if (u == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(u, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Searches for users whose username or email contains the provided query string.
     *
     * @param q optional search term (case-insensitive)
     * @return HTTP 200 with matching users, or 500 on server error
     */
    @GetMapping("/search")
    public ResponseEntity<User[]> search(@RequestParam(name = "q", required = false) String q) {
        try {
            return new ResponseEntity<>(userDao.searchUsers(q), HttpStatus.OK);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a new {@link User}, enforcing unique username/email and reserved-name rules.
     *
     * @param user the {@link User} object to create
     * @return HTTP 201 with the created user, 409 on conflict, or 500 on error
     */
    @PostMapping("")
    public ResponseEntity<?> create(@RequestBody User user) {
        try {
            // Normalize and validate input
            String username = user.getUsername() == null ? "" : user.getUsername().trim();
            String email = user.getEmail() == null ? "" : user.getEmail().trim();

            // Reserved username check
            if ("admin".equalsIgnoreCase(username)) {
                return conflict("Username 'admin' is reserved.");
            }

            // Uniqueness validation
            for (User existing : userDao.getUsers()) {
                if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(username)) {
                    return conflict("Username is already taken.");
                }
                if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(email)) {
                    return conflict("Email is already in use.");
                }
            }

            // Proceed with creation
            user.setUsername(username);
            user.setEmail(email);
            User created = userDao.createUser(user);
            return new ResponseEntity<>(created, HttpStatus.CREATED);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Partially updates fields of an existing {@link User}.
     * <p>
     * Supports updates to username, email, password, and role. Reserved username and uniqueness
     * validation are enforced.
     * </p>
     *
     * @param id    the ID of the user to update
     * @param patch a map of fields and new values to apply
     * @return HTTP 200 with updated user, 404 if not found, 409 on conflict, or 500 on error
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> patch(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        try {
            User current = userDao.getUser(id);
            if (current == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);

            String newUsername = current.getUsername();
            String newEmail = current.getEmail();

            if (patch.containsKey("username"))
                newUsername = String.valueOf(patch.get("username")).trim();
            if (patch.containsKey("email"))
                newEmail = String.valueOf(patch.get("email")).trim();

            // Reserved username check
            if ("admin".equalsIgnoreCase(newUsername)) {
                return conflict("Username 'admin' is reserved.");
            }

            // Uniqueness validation
            for (User existing : userDao.getUsers()) {
                if (existing.getId() == null || existing.getId().equals(id)) continue;
                if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(newUsername)) {
                    return conflict("Username is already taken.");
                }
                if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(newEmail)) {
                    return conflict("Email is already in use.");
                }
            }

            // Apply allowed updates
            if (patch.containsKey("username"))
                current.setUsername(newUsername);
            if (patch.containsKey("email"))
                current.setEmail(newEmail);
            if (patch.containsKey("password"))
                current.setPassword(String.valueOf(patch.get("password")));
            if (patch.containsKey("role"))
                current.setRole(String.valueOf(patch.get("role")));

            User updated = userDao.updateUser(current);
            return new ResponseEntity<>(updated, HttpStatus.OK);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Fully replaces an existing {@link User} with new data.
     *
     * @param id   the ID of the user to update
     * @param user the new user data
     * @return HTTP 200 with updated user, 404 if not found, 409 on conflict, or 500 on error
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> put(@PathVariable String id, @RequestBody User user) {
        try {
            // Reserved username
            if (user.getUsername() != null && "admin".equalsIgnoreCase(user.getUsername().trim())) {
                return conflict("Username 'admin' is reserved.");
            }

            // Normalize and validate uniqueness
            String targetUsername = user.getUsername() == null ? "" : user.getUsername().trim();
            String targetEmail = user.getEmail() == null ? "" : user.getEmail().trim();

            for (User existing : userDao.getUsers()) {
                if (existing.getId() == null || existing.getId().equals(id)) continue;
                if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(targetUsername)) {
                    return conflict("Username is already taken.");
                }
                if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(targetEmail)) {
                    return conflict("Email is already in use.");
                }
            }

            user.setId(id);
            user.setUsername(targetUsername);
            user.setEmail(targetEmail);

            User updated = userDao.updateUser(user);
            if (updated == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(updated, HttpStatus.OK);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a {@link User} by ID.
     *
     * @param id the ID of the user to delete
     * @return HTTP 204 if deleted, 404 if not found, or 500 on error
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        try {
            return new ResponseEntity<>(
                    userDao.deleteUser(id) ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get Shopping Cart
     * @param id
     * @return a {@link ResponseEntity} containing the shopping cart of the user
     */
    @GetMapping("/{id}/cart")
    public ResponseEntity<?> getShoppingCart(@PathVariable String id) {
        try {
            User user = userDao.getUser(id);
            if (user == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(user.getShoppingCart(), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**set shopping cart for user
     * @param id
     * @param cart
     */
    @PutMapping("/{id}/cart")
    public ResponseEntity<?> setShoppingCart(@PathVariable String id, @RequestBody ShoppingCart cart) {
        try {
            User user = userDao.getUser(id);
            if (user == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            user.setShoppingCart(cart);
            userDao.updateUser(user);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * add to user shopping cart
     * @param id
     * @param item
     * @return a {@link ResponseEntity} indicating the result of the operation
     */
    @PostMapping("/{id}/cart/items")
    public ResponseEntity<?> addToShoppingCart(@PathVariable String id, @RequestBody Need item) {
        try {
            User user = userDao.getUser(id);
            if (user == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            user.addToShoppingCart(item);
            userDao.updateUser(user);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**remove from user shopping cart
     * @param id
     * @param item
     * @return a {@link ResponseEntity} indicating the result of the operation
     */
    @DeleteMapping("/{id}/cart/items")
    public ResponseEntity<?> removeFromShoppingCart(@PathVariable String id, @RequestBody Need item) {
        try {
            User user = userDao.getUser(id);
            if (user == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            user.removeFromShoppingCart(item);
            userDao.updateUser(user);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // GET current subscription for a user
    // Check user current plan
    @GetMapping("/{id}/subscription")
    public ResponseEntity<Subscription> getUserSubscription(@PathVariable String id) {
        try {
            User user = userDao.getUser(id);
            if (user == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

            String subId = user.getSubscriptionId();
            if (subId == null || subId.isBlank()) return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

            Subscription sub = subscriptionDao.getSubscription(subId);
            if (sub == null) return ResponseEntity.status(HttpStatus.NO_CONTENT).build(); // dangling id
            return ResponseEntity.ok(sub);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ASSIGN / SWITCH subscription for a user
    // Basically user subscribes to that plan and the id of the subscription gets stored to user's inventory
    // Subscription Backend
    @PutMapping("/{id}/subscription")
    public ResponseEntity<Subscription> assignSubscription(
            @PathVariable String id,
            @RequestParam String planId) {
        try {
            User user = userDao.getUser(id);
            if (user == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

            Subscription plan = subscriptionDao.getSubscription(planId);
            if (plan == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

            user.setSubscriptionId(planId);
            userDao.updateUser(user);
            return ResponseEntity.ok(plan); // return the plan that was assigned
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // CANCEL user subscription
    @DeleteMapping("/{id}/subscription")
    public ResponseEntity<Void> cancelSubscription(@PathVariable String id) {
        try {
            User user = userDao.getUser(id);
            if (user == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

            user.setSubscriptionId(null);
            userDao.updateUser(user);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    /**
     * Helper method that returns an HTTP 409 CONFLICT response with a descriptive message.
     *
     * @param msg the conflict message to include in the response body
     * @return a {@link ResponseEntity} containing a JSON body of the form {"error": msg}
     */
    private ResponseEntity<Map<String, String>> conflict(String msg) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", msg));
    }
}
