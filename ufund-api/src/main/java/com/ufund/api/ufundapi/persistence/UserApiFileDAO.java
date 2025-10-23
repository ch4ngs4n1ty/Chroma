package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.logging.Logger;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;
/**
 * File-based implementation of {@link UserDAO} for managing {@link User} entities.
 * <p>
 * This DAO persists user data in a JSON file and maintains an in-memory map
 * for fast access. It supports all CRUD operations and ensures:
 * </p>
 * <ul>
 *   <li>Reserved usernames (e.g., "admin") cannot be used.</li>
 *   <li>Both username and email are unique (case-insensitive).</li>
 *   <li>Users are stored persistently between application restarts.</li>
 * </ul>
 *
 * <h2>File Format</h2>
 * The file is a JSON array of {@link User} objects stored at
 * {@code data/users.json} by default.
 */

 /**
  * The UserApiFileDAO class provides a file-based implementation of the UserDAO interface,
  * managing User entities with persistent storage in a JSON file.
  * @author kf5601
  * @author qth9368
  */
@Component
public class UserApiFileDAO implements UserDAO {
    /** Logger for this class. */
    private static final Logger LOG = Logger.getLogger(UserApiFileDAO.class.getName());

    /** Pattern to match user IDs of the form "user-<n>". */
    private static final Pattern USER_ID_PATTERN = Pattern.compile("^user-(\\d+)$");

    /** Jackson object mapper for JSON serialization/deserialization. */
    private final ObjectMapper objectMapper;

    /** The path to the JSON file where users are stored. */
    private final String filename;

    /** In-memory cache of all users, keyed by unique user ID. */
    private Map<String, User> users = new TreeMap<>();

    /** Counter used to generate the next unique numeric user ID. */
    private int nextNumericId = 1;

    /**
     * Constructs a {@code UserApiFileDAO} that reads and writes user data
     * from the specified JSON file.
     *
     * @param filename       the path to the user JSON file (default: {@code data/users.json})
     * @param objectMapper   the Jackson {@link ObjectMapper} used for JSON I/O
     * @throws IOException if an error occurs during initial loading
     */
    public UserApiFileDAO(
            @Value("${users.file:data/users.json}") String filename,
            ObjectMapper objectMapper
    ) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /**
     * Generates a new unique user ID in the format {@code user-<n>}.
     *
     * @return the generated user ID string
     */
    private synchronized String generateId() {
        return "user-" + (nextNumericId++);
    }

    /**
     * Ensures that the directory containing the data file exists.
     *
     * @param p the path to verify or create
     * @throws IOException if directory creation fails
     */
    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) Files.createDirectories(parent);
    }

    /**
     * Updates the {@link #nextNumericId} counter by scanning existing users.
     *
     * @param values the collection of current {@link User} records
     */
    private void updateNextIdFromExisting(Collection<User> values) {
        int max = 0;
        for (User u : values) {
            String id = u.getId();
            if (id == null) continue;
            Matcher m = USER_ID_PATTERN.matcher(id);
            if (m.matches()) {
                try {
                    int k = Integer.parseInt(m.group(1));
                    if (k > max) max = k;
                } catch (NumberFormatException ignored) {}
            }
        }
        nextNumericId = Math.max(max + 1, 1);
    }

    /**
     * Loads all users from the JSON file into memory.
     * <ul>
     *   <li>If the file exists and is non-empty, it is parsed into {@link User} objects.</li>
     *   <li>Missing IDs are automatically generated.</li>
     *   <li>If the file does not exist, a new empty one is created.</li>
     * </ul>
     *
     * @throws IOException if loading or file I/O fails
     */
    private void load() throws IOException {
        Path path = Paths.get(filename);
        if (Files.exists(path) && Files.size(path) > 0) {
            try (InputStream is = Files.newInputStream(path)) {
                User[] list = objectMapper.readValue(is, User[].class);
                for (User u : list) {
                    if (u.getId() == null || u.getId().isBlank()) u.setId(generateId());
                    users.put(u.getId(), u);
                }
                updateNextIdFromExisting(users.values());
                return;
            }
        }
        ensureParentDirectoryExists(path);
        save();
    }

    /**
     * Saves all in-memory {@link User} data back to the JSON file.
     *
     * @throws IOException if writing to the file fails
     */
    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        User[] list = users.values().toArray(new User[0]);
        try (OutputStream os = Files.newOutputStream(
                path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, list);
        }
    }

    /** {@inheritDoc} */
    @Override
    public User[] getUsers() {
        return users.values().toArray(new User[0]);
    }

    /** {@inheritDoc} */
    @Override
    public User getUser(String id) {
        return users.get(id);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Searches both username and email fields (case-insensitive).
     * </p>
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * Performs reserved name and uniqueness validation before creation.
     * If successful, assigns a unique ID and persists changes to disk.
     * </p>
     *
     * @throws IOException if validation or writing fails
     */
    @Override
    public User createUser(User user) throws IOException {
        if (user.getUsername() != null && "admin".equalsIgnoreCase(user.getUsername().trim())) {
            throw new IOException("Reserved username.");
        }
        for (User existing : users.values()) {
            if (existing.getUsername() != null && user.getUsername() != null &&
                existing.getUsername().equalsIgnoreCase(user.getUsername())) {
                throw new IOException("Username already exists.");
            }
            if (existing.getEmail() != null && user.getEmail() != null &&
                existing.getEmail().equalsIgnoreCase(user.getEmail())) {
                throw new IOException("Email already exists.");
            }
        }

        if (user.getId() == null || user.getId().isBlank() || users.containsKey(user.getId())) {
            user.setId(generateId());
        }
        users.put(user.getId(), user);
        save();
        return user;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ensures uniqueness of username and email during updates.
     * Returns {@code null} if the target user ID does not exist.
     * </p>
     *
     * @throws IOException if validation or persistence fails
     */
    @Override
    public User updateUser(User user) throws IOException {
        if (user.getId() == null || !users.containsKey(user.getId())) return null;

        for (User existing : users.values()) {
            if (existing.getId().equals(user.getId())) continue;
            if (existing.getUsername() != null && user.getUsername() != null &&
                existing.getUsername().equalsIgnoreCase(user.getUsername())) {
                throw new IOException("Username already exists.");
            }
            if (existing.getEmail() != null && user.getEmail() != null &&
                existing.getEmail().equalsIgnoreCase(user.getEmail())) {
                throw new IOException("Email already exists.");
            }
        }

        users.put(user.getId(), user);
        save();
        return user;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Retrieves the shopping cart for the specified user.
     * </p>
     *
     * @param id the user ID
     * @return the user's shopping cart, or {@code null} if not found
     * @throws IOException if an error occurs during retrieval
     */
    @Override
    public ShoppingCart getUserShoppingCart(String id) throws IOException {
        User user = getUser(id);
        return user != null ? user.getShoppingCart() : null;
    }

    /**
     * {@inheritDoc}
     * <p>set user shopping cart</p>
     * @param id
     * @return ShoppingCart
     */
    @Override
    public void setUserShoppingCart(String id, ShoppingCart shoppingCart) throws IOException {
        User user = getUser(id);
        if (user != null) {
            user.setShoppingCart(shoppingCart);
            users.put(user.getId(), user);
            save();
        }
    }


    /**
     * {@inheritDoc}
     * <p>add to user shopping cart</p>
     * @param id
     * @return void
     */
    @Override
    public void addToUserShoppingCart(String id, Need item) throws IOException {
        User user = getUser(id);
        if (user != null) {
            ShoppingCart cart = user.getShoppingCart();
            cart.addItem(item);
            user.setShoppingCart(cart);
            users.put(user.getId(), user);
            save();
        }
    }

    /**
     * {@inheritDoc}
     * <p>remove from user shopping cart</p>
     * @param id
     * @param item
     * @return void
     */
    @Override
    public void removeFromUserShoppingCart(String id, Need item) throws IOException {
        User user = getUser(id);
        if (user != null) {
            ShoppingCart cart = user.getShoppingCart();
            cart.removeItem(item);
            user.setShoppingCart(cart);
            users.put(user.getId(), user);
            save();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Removes the user with the given ID and persists the updated list.
     * </p>
     */
    @Override
    public boolean deleteUser(String id) throws IOException {
        if (users.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }
}