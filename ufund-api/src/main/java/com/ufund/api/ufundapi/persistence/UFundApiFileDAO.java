package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.UFund;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class UFundApiFileDAO implements UFundDAO {
    private static final Logger LOG = Logger.getLogger(UFundApiFileDAO.class.getName());
    private static final Pattern SUB_ID_PATTERN = Pattern.compile("^sub-(\\d+)$");

    private final ObjectMapper objectMapper;
    private final String filename;

    private Map<String, UFund> subscriptions; // in-memory cache keyed by string id
    private int nextNumericId = 1;            // for generating new "sub-<n>" ids

    public UFundApiFileDAO(
            @Value("${subscriptions.file:data/subscriptions.json}") String filename,
            ObjectMapper objectMapper
    ) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /** Generate "sub-<n>" using the nextNumericId counter */
    private synchronized String generateId() {
        return "sub-" + (nextNumericId++);
    }

    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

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

    /** Loads from filesystem first; if missing, tries classpath; otherwise creates empty file */
    private void load() throws IOException {
        subscriptions = new TreeMap<>();

        Path path = Paths.get(filename);
        if (Files.exists(path) && Files.size(path) > 0) {
            try (InputStream is = Files.newInputStream(path)) {
                UFund[] list = objectMapper.readValue(is, UFund[].class);
                for (UFund s : list) {
                    if (s.getId() == null || s.getId().isBlank()) {
                        // backfill an id if missing
                        s.setId(generateId());
                    }
                    subscriptions.put(s.getId(), s);
                }
                updateNextIdFromExisting(subscriptions.values());
                return;
            }
        }

        // Fallback to classpath resource (e.g., src/main/resources/data/subscriptions.json)
        // ClassPathResource cpr = new ClassPathResource(filename);
        // if (!cpr.exists() && filename.startsWith("data/")) {
        //     cpr = new ClassPathResource("data/subscriptions.json");
        // }
        // if (cpr.exists()) {
        //     try (InputStream is = cpr.getInputStream()) {
        //         UFund[] list = objectMapper.readValue(is, UFund[].class);
        //         for (UFund s : list) {
        //             if (s.getId() == null || s.getId().isBlank()) {
        //                 s.setId(generateId());
        //             }
        //             subscriptions.put(s.getId(), s);
        //         }
        //         updateNextIdFromExisting(subscriptions.values());

        //         // materialize to filesystem for future writes
        //         ensureParentDirectoryExists(path);
        //         save();
        //         return;
        //     }
        // }

        // Nothing found: create empty file on disk
        ensureParentDirectoryExists(path);
        save();
    }

    /** Saves memory cache to disk */
    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        UFund[] list = subscriptions.values().toArray(new UFund[0]);
        try (OutputStream os = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, list);
        }
    }

    @Override
    public UFund[] getSubscriptions() {
        return subscriptions.values().toArray(new UFund[0]);
    }

    @Override
    public UFund getSubscription(String id) {
        return subscriptions.get(id);
    }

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

    @Override
    public UFund createSubscription(UFund subscription) throws IOException {
        // If no id provided, generate one
        if (subscription.getId() == null || subscription.getId().isBlank()) {
            subscription.setId(generateId());
        } else if (subscriptions.containsKey(subscription.getId())) {
            // If id exists, generate a new one to avoid conflict
            subscription.setId(generateId());
        }
        subscriptions.put(subscription.getId(), subscription);
        save();
        return subscription;
    }

    @Override
    public UFund updateSubscription(UFund subscription) throws IOException {
        if (subscription.getId() == null || !subscriptions.containsKey(subscription.getId())) {
            return null;
        }
        subscriptions.put(subscription.getId(), subscription);
        save();
        return subscription;
    }

    @Override
    public boolean deleteSubscription(String id) throws IOException {
        if (subscriptions.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }
}
