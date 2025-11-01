package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.ufund.api.ufundapi.model.Bundle;

/**
 * JSON file-based persistence for Bundles
 */
@Component
public class BundleFileDAO implements BundleDAO {
    private static final Logger LOG = Logger.getLogger(BundleFileDAO.class.getName());
    private Map<String, Bundle> bundles;
    private final ObjectMapper objectMapper;
    private final String filename;

    public BundleFileDAO(@Value("${bundles.file}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    private Bundle[] getBundlesArray() { return getBundlesArray(null); }

    private Bundle[] getBundlesArray(String containsText) {
        ArrayList<Bundle> list = new ArrayList<>();
        for (Bundle b : bundles.values()) {
            if (containsText == null || (b.getName() != null && b.getName().toLowerCase().contains(containsText.toLowerCase()))) {
                list.add(b);
            }
        }
        Bundle[] arr = new Bundle[list.size()];
        list.toArray(arr);
        return arr;
    }

    private boolean save() throws IOException {
        Bundle[] arr = getBundlesArray();
        objectMapper.writeValue(new File(filename), arr);
        return true;
    }

    private boolean load() throws IOException {
        bundles = new TreeMap<>();
        File file = new File(filename);
        if (file.exists() && file.length() > 0) {
            Bundle[] arr = objectMapper.readValue(file, Bundle[].class);
            for (Bundle b : arr) {
                bundles.put(b.getId(), b);
            }
        } else {
            // initialize empty store
            save();
        }
        return true;
    }

    @Override
    public Bundle[] getBundles() throws IOException { synchronized (bundles) { return getBundlesArray(); } }

    @Override
    public Bundle[] findBundles(String containsText) throws IOException { synchronized (bundles) { return getBundlesArray(containsText); } }

    @Override
    public Bundle getBundle(String id) throws IOException { synchronized (bundles) { return bundles.get(id); } }

    @Override
    public Bundle createBundle(Bundle bundle) throws IOException {
        synchronized (bundles) {
            if (bundles.containsKey(bundle.getId())) {
                return null; // conflict
            }
            bundles.put(bundle.getId(), bundle);
            save();
            return bundle;
        }
    }

    @Override
    public Bundle updateBundle(Bundle bundle) throws IOException {
        synchronized (bundles) {
            if (!bundles.containsKey(bundle.getId())) return null;
            bundles.put(bundle.getId(), bundle);
            save();
            return bundle;
        }
    }

    @Override
    public boolean deleteBundle(String id) throws IOException {
        synchronized (bundles) {
            if (bundles.containsKey(id)) {
                bundles.remove(id);
                return save();
            }
            return false;
        }
    }
}

