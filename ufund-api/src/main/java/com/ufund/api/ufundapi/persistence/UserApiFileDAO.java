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

@Component
public class UserApiFileDAO implements UserDAO {
    private static final Logger LOG = Logger.getLogger(UserApiFileDAO.class.getName());
    private static final Pattern USER_ID_PATTERN = Pattern.compile("^user-(\\d+)$");

    private final ObjectMapper objectMapper;
    private final String filename;

    private Map<String, User> users = new TreeMap<>();
    private int nextNumericId = 1;

    public UserApiFileDAO(@Value("${users.file:data/users.json}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    private synchronized String generateId() { return "user-" + (nextNumericId++); }

    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) Files.createDirectories(parent);
    }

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

    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        User[] list = users.values().toArray(new User[0]);
        try (OutputStream os = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, list);
        }
    }

    @Override public User[] getUsers() { return users.values().toArray(new User[0]); }
    @Override public User getUser(String id) { return users.get(id); }

    @Override
    public User[] searchUsers(String containsText) {
        if (containsText == null || containsText.isBlank()) return getUsers();
        String needle = containsText.toLowerCase();
        ArrayList<User> matches = new ArrayList<>();
        for (User u : users.values()) {
            String uname = u.getUsername() == null ? "" : u.getUsername();
            String email = u.getEmail() == null ? "" : u.getEmail();
            if (uname.toLowerCase().contains(needle) || email.toLowerCase().contains(needle)) matches.add(u);
        }
        return matches.toArray(new User[0]);
    }

    @Override
    public User createUser(User user) throws IOException {
        // Guard here as well (controller already validates)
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

    @Override
    public User updateUser(User user) throws IOException {
        if (user.getId() == null || !users.containsKey(user.getId())) return null;

        // Guard uniqueness on update too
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

    @Override
    public boolean deleteUser(String id) throws IOException {
        if (users.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }
}
