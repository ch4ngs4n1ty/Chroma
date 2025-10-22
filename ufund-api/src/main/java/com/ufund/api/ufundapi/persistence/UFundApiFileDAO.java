package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.UFund;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * File-backed implementation of {@link UFundDAO} that stores subscription plans
 * ({@link UFund}) as JSON on disk.
 * <p>
 * This DAO provides a simple persistence mechanism for the Chroma / UFund API by:
 * <ul>
 *   <li>Loading subscriptions from a JSON file at startup</li>
 *   <li>Maintaining an in-memory cache keyed by subscription ID</li>
 *   <li>Generating unique IDs of the form {@code sub-<n>}</li>
 *   <li>Persisting updates back to disk after every change</li>
 * </ul>
 *
 * <h2>Storage Format</h2>
 * The file stores an array of {@link UFund} objects in JSON format.
 * Each subscription has a unique identifier and descriptive metadata.
 */
@Component
public class UFundApiFileDAO implements UFundDAO {
    /** Logger for this class. */
    private static final Logger LOG = Logger.getLogger(UFundApiFileDAO.class.getName());

    /** Pattern to extract numeric ID suffixes from strings like "sub-123". */
    private static final Pattern SUB_ID_PATTERN = Pattern.compile("^sub-(\\d+)$");

    /** Jackson mapper for serializing/deserializing JSON. */
    private final ObjectMapper objectMapper;

    /** File path where subscription data is stored. */
    private final String filename;

    /** In-memory cache of subscriptions keyed by ID. */
    private Map<String, UFund> subscriptions;

    /** Counter used to generate the next unique numeric ID. */
    private int nextNumericId = 1;

    /**
     * Constructs a {@code UFundApiFileDAO} with the specified file path and object mapper.
     * <p>
     * Automatically loads existing data from the file system or initializes an empty
     * collection if the file does not exist.
     * </p>
     *
     * @param filename       the path to the JSON file (default: {@code data/subscriptions.json})
     * @param objectMapper   the {@link ObjectMapper} used for JSON operations
     * @throws IOException if loading the file fails
     */
    public UFundApiFileDAO(
            @Value("${subscriptions.file:data/subscriptions.json}") String filename,
            ObjectMapper objectMapper
    ) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /**
     * Generates a new unique subscription ID in the format {@code sub-<n>}.
     *
     * @return a new unique subscription ID string
     */
    private synchronized String generateId() {
        return "sub-" + (nextNumericId++);
    }

    /**
     * Ensures the parent directory for a file path exists.
     *
     * @param p the path whose parent should be created if missing
     * @throws IOException if directory creation fails
     */
    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    /**
     * Updates {@link #nextNumericId} based on the highest numeric suffix found in
     * existing subscription IDs.
     *
     * @param values the collection of existing subscriptions
     */
    private void updateNextIdFromExisting(Collection<UFund> values) {
        int max = 0;
        for (UFund s : values) {
            String id = s.getId();
            if (id == null) continue;
            Matcher m = SUB_ID_PATTERN.matcher(id);
            if (m.matches()) {
                try {
                    int n = Integer.parseInt(m.group(1));
                    if (n > max) max = n;
                } catch (NumberFormatException ignored) {}
            }
        }
        nextNumericId = Math.max(max + 1, 1);
    }

    /**
     * Loads subscription data from disk.
     * <ul>
     *   <li>Attempts to read from {@link #filename}</li>
     *   <li>Generates missing IDs if necessary</li>
     *   <li>If file is missing or empty, initializes an empty file</li>
     * </ul>
     *
     * @throws IOException if reading fails
     */
    private void load() throws IOException {
        subscriptions = new TreeMap<>();

        Path path = Paths.get(filename);
        if (Files.exists(path) && Files.size(path) > 0) {
            try (InputStream is = Files.newInputStream(path)) {
                UFund[] list = objectMapper.readValue(is, UFund[].class);
                for (UFund s : list) {
                    if (s.getId() == null || s.getId().isBlank()) {
                        s.setId(generateId());
                    }
                    subscriptions.put(s.getId(), s);
                }
                updateNextIdFromExisting(subscriptions.values());
                return;
            }
        }

        ensureParentDirectoryExists(path);
        save();
    }

    /**
     * Persists the in-memory subscription list to the configured JSON file.
     *
     * @throws IOException if writing fails
     */
    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        UFund[] list = subscriptions.values().toArray(new UFund[0]);
        try (OutputStream os = Files.newOutputStream(
                path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, list);
        }
    }

    /** {@inheritDoc} */
    @Override
    public UFund[] getSubscriptions() {
        return subscriptions.values().toArray(new UFund[0]);
    }

    /** {@inheritDoc} */
    @Override
    public UFund getSubscription(String id) {
        return subscriptions.get(id);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Matching is case-insensitive and checks only the subscription's name field.
     * </p>
     */
    @Override
    public UFund[] searchSubscriptions(String containsText) {
        if (containsText == null || containsText.isBlank()) return getSubscriptions();
        String needle = containsText.toLowerCase();
        ArrayList<UFund> matches = new ArrayList<>();
        for (UFund s : subscriptions.values()) {
            String name = s.getName() == null ? "" : s.getName();
            if (name.toLowerCase().contains(needle)) matches.add(s);
        }
        return matches.toArray(new UFund[0]);
    }

    /**
     * {@inheritDoc}
     * <p>
     * If the provided subscription has a missing or duplicate ID, a new one
     * is generated automatically. The collection is saved immediately.
     * </p>
     */
    @Override
    public UFund createSubscription(UFund subscription) throws IOException {
        if (subscription.getId() == null || subscription.getId().isBlank()
                || subscriptions.containsKey(subscription.getId())) {
            subscription.setId(generateId());
        }
        subscriptions.put(subscription.getId(), subscription);
        save();
        return subscription;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Updates an existing subscription if found; returns {@code null} otherwise.
     * </p>
     */
    @Override
    public UFund updateSubscription(UFund subscription) throws IOException {
        if (subscription.getId() == null || !subscriptions.containsKey(subscription.getId())) {
            return null;
        }
        subscriptions.put(subscription.getId(), subscription);
        save();
        return subscription;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Deletes a subscription by ID and persists changes only if a record was removed.
     * </p>
     */
    @Override
    public boolean deleteSubscription(String id) throws IOException {
        if (subscriptions.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }
}
