package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.logging.Logger;

@Component
public class NeedsApiFileDAO implements NeedsDAO {
    private static final Logger LOG = Logger.getLogger(NeedsApiFileDAO.class.getName());
    private static final Pattern NEED_ID_PATTERN = Pattern.compile("^need-(\\d+)$");

    private final ObjectMapper objectMapper;
    private final String filename;

    private Map<String, Need> needs = new TreeMap<>();
    private int nextNumericId = 1;

    public NeedsApiFileDAO(
            @Value("${needs.file:data/needs.json}") String filename,
            ObjectMapper objectMapper
    ) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    private synchronized String generateId() { return "need-" + (nextNumericId++); }

    private void ensureParentDirectoryExists(Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null && !Files.exists(parent)) Files.createDirectories(parent);
    }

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
        // ClassPathResource cpr = new ClassPathResource(filename);
        // if (!cpr.exists() && filename.startsWith("data/")) cpr = new ClassPathResource("data/needs.json");
        // if (cpr.exists()) {
        //     try (InputStream is = cpr.getInputStream()) {
        //         Need[] list = objectMapper.readValue(is, Need[].class);
        //         for (Need n : list) {
        //             if (n.getId() == null || n.getId().isBlank()) n.setId(generateId());
        //             needs.put(n.getId(), n);
        //         }
        //         updateNextIdFromExisting(needs.values());
        //         // materialize to filesystem for future writes
        //         ensureParentDirectoryExists(path);
        //         save();
        //         return;
        //     }
        // }
        ensureParentDirectoryExists(path);
        save();
    }

    private void save() throws IOException {
        Path path = Paths.get(filename);
        ensureParentDirectoryExists(path);
        Need[] list = needs.values().toArray(new Need[0]);
        try (OutputStream os = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(os, list);
        }
    }

    @Override public Need[] getNeeds() { return needs.values().toArray(new Need[0]); }
    @Override public Need getNeed(String id) { return needs.get(id); }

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

    @Override
    public Need createNeed(Need need) throws IOException {
        if (need.getId() == null || need.getId().isBlank() || needs.containsKey(need.getId())) {
            need.setId(generateId());
        }
        needs.put(need.getId(), need);
        save();
        return need;
    }

    @Override
    public Need updateNeed(Need need) throws IOException {
        if (need.getId() == null || !needs.containsKey(need.getId())) return null;
        needs.put(need.getId(), need);
        save();
        return need;
    }

    @Override
    public boolean deleteNeed(String id) throws IOException {
        if (needs.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }
}
