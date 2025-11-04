package com.ufund.api.ufundapi.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.User;

/**
 * DAO for User objects stored in a JSON file.
 * @author kf5601
 * @author qth9368
 */
@Component
public class UserApiFileDAO implements UserDAO {
    private static final Logger LOG = Logger.getLogger(UserApiFileDAO.class.getName());

    /** Accept both plain numeric ids ("1") and legacy "user-<n>" */
    private static final Pattern NUMERIC_ID = Pattern.compile("^(\\d+)$");
    private static final Pattern LEGACY_USER_ID = Pattern.compile("^user-(\\d+)$");

    private final ObjectMapper objectMapper;
    private final String filename;

    /** userId -> user */
    private Map<String, User> users = new TreeMap<>();

    /** Next numeric id to assign (stored as String) */
    private int nextNumericId = 1;

    public UserApiFileDAO(
            @Value("${users.file:data/users.json}") String filename,
            ObjectMapper objectMapper
    ) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /** Generates the next numeric id as a String ("1","2",...) */
    private synchronized String generateId() {
        return String.valueOf(nextNumericId++);
    }

    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) Files.createDirectories(parent);
    }

    /** Find the largest numeric id among users and set nextNumericId = max+1 */
    private void updateNextIdFromExisting(Collection<User> values) {
        int max = 0;
        for (User u : values) {
            String id = u.getId();
            if (id == null || id.isBlank()) continue;

            Integer num = tryParseId(id);
            if (num != null && num > max) max = num;
        }
        nextNumericId = Math.max(max + 1, 1);
    }

    /** Try to parse id from either "123" or "user-123". Returns null if not parseable. */
    private Integer tryParseId(String id) {
        Matcher m1 = NUMERIC_ID.matcher(id);
        if (m1.matches()) return Integer.parseInt(m1.group(1));
        Matcher m2 = LEGACY_USER_ID.matcher(id);
        if (m2.matches()) return Integer.parseInt(m2.group(1));
        return null;
    }

    /** Load users from JSON file */
    private void load() throws IOException {
        Path path = Paths.get(filename);
        if (Files.exists(path) && Files.size(path) > 0) {
            try (InputStream is = Files.newInputStream(path)) {
                User[] list = objectMapper.readValue(is, User[].class);
                for (User u : list) {
                    // Normalize id: keep whatever is in file, but if missing—assign later.
                    if (u.getId() == null || u.getId().isBlank()) {
                        u.setId(generateId());
                    }
                    // Always ensure cart is non-null
                    if (u.getShoppingCart() == null) {
                        u.setShoppingCart(new ShoppingCart());
                    }
                    users.put(u.getId(), u);
                }
                updateNextIdFromExisting(users.values());
                return;
            }
        }
        ensureParentDirectoryExists(path);
        save();
    }

    /** Save users to JSON file */
    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        User[] list = users.values().toArray(new User[0]);
        try (OutputStream os = Files.newOutputStream(
                path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, list);
        }
    }

    /** Get all users */
    @Override
    public User[] getUsers() {
        return users.values().toArray(new User[0]);
    }

    /** Get user by id */
    @Override
    public User getUser(String id) {
        return users.get(id);
    }

    /** Search users by username or email containing the given text (case-insensitive) */
    @Override
    public User[] searchUsers(String containsText) {
        if (containsText == null || containsText.isBlank()) return getUsers();
        String needle = containsText.toLowerCase();
        ArrayList<User> matches = new ArrayList<>();
        for (User u : users.values()) {
            String uname = u.getUsername() == null ? "" : u.getUsername();
            String email = u.getEmail() == null ? "" : u.getEmail();
            if (uname.toLowerCase().contains(needle) || email.toLowerCase().contains(needle)) {
                matches.add(u);
            }
        }
        return matches.toArray(new User[0]);
    }

    /** Create a new user */
    @Override
    public User createUser(User user) throws IOException {
        // Normalize role: default to HELPER unless ADMIN explicitly provided
        String role = (user.getRole() == null ? "HELPER" : user.getRole().trim());
        role = role.equalsIgnoreCase("ADMIN") ? "ADMIN" : "HELPER";
        user.setRole(role);

        // Assign a numeric id if missing or already taken
        if (user.getId() == null || user.getId().isBlank() || users.containsKey(user.getId())) {
            user.setId(generateId());
        }

        // Ensure the new user always has a non-null empty cart
        if (user.getShoppingCart() == null) {
            user.setShoppingCart(new ShoppingCart());
        }

        users.put(user.getId(), user);
        save();
        return user;
    }
    /** Update an existing user */
    @Override
    public User updateUser(User user) throws IOException {
        if (user.getId() == null || !users.containsKey(user.getId())) return null;

        // Keep cart non-null
        if (user.getShoppingCart() == null) {
            user.setShoppingCart(new ShoppingCart());
        }

        // Normalize role values as we save
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("HELPER");
        } else if (!user.getRole().equalsIgnoreCase("ADMIN")) {
            user.setRole("HELPER");
        } else {
            user.setRole("ADMIN");
        }

        users.put(user.getId(), user);
        save();
        return user;
    }

    /** Get user's shopping cart */
    @Override
    public ShoppingCart getUserShoppingCart(String id) throws IOException {
        User user = getUser(id);
        if (user == null) return null;
        if (user.getShoppingCart() == null) {
            user.setShoppingCart(new ShoppingCart());
            users.put(user.getId(), user);
            save();
        }
        return user.getShoppingCart();
    }

    /** Set user's shopping cart */
    @Override
    public void setUserShoppingCart(String id, ShoppingCart shoppingCart) throws IOException {
        User user = getUser(id);
        if (user != null) {
            user.setShoppingCart(shoppingCart == null ? new ShoppingCart() : shoppingCart);
            users.put(user.getId(), user);
            save();
        }
    }

    /** Add item to user's shopping cart */
    @Override
    public void addToUserShoppingCart(String id, Need item) throws IOException {
        User user = getUser(id);
        if (user != null) {
            ShoppingCart cart = user.getShoppingCart();
            if (cart == null) cart = new ShoppingCart();
            cart.addItem(item);
            user.setShoppingCart(cart);
            users.put(user.getId(), user);
            save();
        }
    }

    /** Remove item from user's shopping cart */
    @Override
    public void removeFromUserShoppingCart(String id, Need item) throws IOException {
        User user = getUser(id);
        if (user != null) {
            ShoppingCart cart = user.getShoppingCart();
            if (cart == null) cart = new ShoppingCart();
            cart.removeItem(item);
            user.setShoppingCart(cart);
            users.put(user.getId(), user);
            save();
        }
    }

    /** Delete a user by id */
    @Override
    public boolean deleteUser(String id) throws IOException {
        if (users.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }
}
