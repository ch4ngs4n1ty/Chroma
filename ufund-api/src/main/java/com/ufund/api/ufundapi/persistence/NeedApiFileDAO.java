package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.logging.Logger;

/**
 * File-backed implementation of {@link NeedsDAO} that persists {@link Need} objects
 * as a JSON array on disk.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Load needs from a JSON file at startup</li>
 *   <li>Generate sequential IDs in the form {@code need-<number>}</li>
 *   <li>Provide CRUD and search over an in-memory {@link Map}</li>
 *   <li>Persist all changes back to the JSON file</li>
 * </ul>
 *
 * <h2>Storage Format</h2>
 * The file stores a JSON array of {@code Need} objects. On write, the array is
 * overwritten with a pretty-printed representation.
 */
@Component
public class NeedsApiFileDAO implements NeedsDAO {
    /** Logger for diagnostics. */
    private static final Logger LOG = Logger.getLogger(NeedsApiFileDAO.class.getName());

    /** Pattern used to extract the numeric portion from IDs like {@code need-42}. */
    private static final Pattern NEED_ID_PATTERN = Pattern.compile("^need-(\\d+)$");

    /** Jackson mapper used for (de)serialization. */
    private final ObjectMapper objectMapper;

    /** Path to the JSON file (e.g., {@code data/needs.json}). */
    private final String filename;

    /** In-memory index of needs keyed by ID. */
    private Map<String, Need> needs = new TreeMap<>();

    /** Next numeric id to allocate (used by {@link #generateId()}). */
    private int nextNumericId = 1;

    /**
     * Constructs the DAO, initializing file path and mapper, then loading data.
     *
     * @param filename       path to the JSON file; defaults to {@code data/needs.json} via {@code @Value}
     * @param objectMapper   Jackson object mapper
     * @throws IOException if the file cannot be read or created on first save
     */
    public NeedsApiFileDAO(
            @Value("${needs.file:data/needs.json}") String filename,
            ObjectMapper objectMapper
    ) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /**
     * Generates a new unique {@code need-<n>} ID and increments the counter.
     *
     * @return a new unique ID string
     */
    private synchronized String generateId() { return "need-" + (nextNumericId++); }

    /**
     * Ensures the parent directory of the given path exists, creating it if necessary.
     *
     * @param p path whose parent directory should exist
     * @throws IOException if directory creation fails
     */
    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) Files.createDirectories(parent);
    }

    /**
     * Scans existing Need IDs and updates {@link #nextNumericId} so new IDs
     * will be strictly larger than any previously seen numeric suffix.
     *
     * @param values collection of existing needs
     */
    private void updateNextIdFromExisting(Collection<Need> values) {
        int max = 0;
        for (Need n : values) {
            String id = n.getId();
            if (id == null) continue;
            Matcher m = NEED_ID_PATTERN.matcher(id);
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
     * Loads needs from {@link #filename} into memory.
     * <ul>
     *   <li>If the file exists and is non-empty, it is parsed into an array of {@link Need}.</li>
     *   <li>Any need missing an ID is assigned a generated one.</li>
     *   <li>{@link #nextNumericId} is advanced past the largest discovered numeric suffix.</li>
     *   <li>If the file does not exist or is empty, an empty collection is created and saved.</li>
     * </ul>
     *
     * @throws IOException if reading the file fails
     */
    private void load() throws IOException {
        Path path = Paths.get(filename);
        if (Files.exists(path) && Files.size(path) > 0) {
            try (InputStream is = Files.newInputStream(path)) {
                Need[] list = objectMapper.readValue(is, Need[].class);
                for (Need n : list) {
                    if (n.getId() == null || n.getId().isBlank()) n.setId(generateId());
                    needs.put(n.getId(), n);
                }
                updateNextIdFromExisting(needs.values());
                return;
            }
        }
        ensureParentDirectoryExists(path);
        save();
    }

    /**
     * Persists the in-memory needs map to {@link #filename} as a JSON array.
     *
     * @throws IOException if writing fails
     */
    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        Need[] list = needs.values().toArray(new Need[0]);
        try (OutputStream os = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, list);
        }
    }

    /** {@inheritDoc} */
    @Override public Need[] getNeeds() { return needs.values().toArray(new Need[0]); }

    /** {@inheritDoc} */
    @Override public Need getNeed(String id) { return needs.get(id); }

    /**
     * {@inheritDoc}
     * <p>
     * Matching is case-insensitive and performed against the {@code name} field.
     * If the query is blank or {@code null}, all needs are returned.
     * </p>
     */
    @Override
    public Need[] searchNeeds(String containsText) {
        if (containsText == null || containsText.isBlank()) return getNeeds();
        String needle = containsText.toLowerCase();
        ArrayList<Need> matches = new ArrayList<>();
        for (Need n : needs.values()) {
            String name = n.getName() == null ? "" : n.getName();
            if (name.toLowerCase().contains(needle)) matches.add(n);
        }
        return matches.toArray(new Need[0]);
    }

    /**
     * {@inheritDoc}
     * <p>
     * If the provided {@link Need} has a missing/blank ID or collides with an existing ID,
     * a new ID is generated before insertion. The full collection is saved to disk after insert.
     * </p>
     */
    @Override
    public Need createNeed(Need need) throws IOException {
        if (need.getId() == null || need.getId().isBlank() || needs.containsKey(need.getId())) {
            need.setId(generateId());
        }
        needs.put(need.getId(), need);
        save();
        return need;
    }

    /**
     * {@inheritDoc}
     * <p>
     * If the target need does not exist, {@code null} is returned. On success, the entire
     * collection is saved to disk.
     * </p>
     */
    @Override
    public Need updateNeed(Need need) throws IOException {
        if (need.getId() == null || !needs.containsKey(need.getId())) return null;
        needs.put(need.getId(), need);
        save();
        return need;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The collection is persisted to disk only if a need was actually removed.
     * </p>
     */
    @Override
    public boolean deleteNeed(String id) throws IOException {
        if (needs.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }
}
