package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Subscription;

/**
 * JSON file-backed implementation of {@link SubscriptionDAO}.
 *
 * Stores subscriptions in a single JSON file and assigns ids in the form
 * {@code sub-<n>} when missing. Thread-safety is provided by synchronizing on
 * the internal map for all read/write operations.
 */
@Component
public class SubscriptionFileDAO implements SubscriptionDAO{
    
    private static final Logger LOG = Logger.getLogger(SubscriptionFileDAO.class.getName());

    private Map<String, Subscription> subscriptions; // keyed by id
    private final ObjectMapper objectMapper;
    private final String filename;

    private static final String ID_PREFIX = "sub-";
    private static final Pattern SUB_ID = Pattern.compile("^sub-(\\d+)$"); // <-- parse "sub-123"

    private int nextNumericId = 1;  // at the top of the class

    /**
     * Creates a file-backed DAO for subscriptions and loads existing data.
     * @param filename path to the JSON file
     * @param objectMapper Jackson mapper used for serialization
     */
    public SubscriptionFileDAO(
            @Value("${subscriptions.file:data/subscriptions.json}") String filename,
            ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /** helpers */
    private Subscription[] toArray() { return toArray(null); }

    /** Converts the map into a filtered array by name, if provided. */
    private Subscription[] toArray(String containsText) {
        ArrayList<Subscription> list = new ArrayList<>();
        for (Subscription s : subscriptions.values()) {
            if (containsText == null) {
                list.add(s);
            } else {
                String name = s.getName() == null ? "" : s.getName();
                if (name.toLowerCase().contains(containsText.toLowerCase())) list.add(s);
            }
        }
        return list.toArray(new Subscription[list.size()]);
    }

    /** Writes the current state to disk. */
    private boolean save() throws IOException {
        Subscription[] arr = toArray();
        objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filename), arr);
        return true;
    }

    /** Loads the JSON file and initializes the id counter. */
    private boolean load() throws IOException {
        subscriptions = new TreeMap<>();
        File file = new File(filename);
        if (file.exists() && file.length() > 0) {
            Subscription[] arr = objectMapper.readValue(file, Subscription[].class);
            for (Subscription s : arr) {
                if (s.getId() != null) subscriptions.put(s.getId(), s);
            }
        } else {
            // initialize empty store (or seed if you prefer)
            save();
        }

        int max = 0;

        for (String k : subscriptions.keySet()) {

            Matcher m = SUB_ID.matcher(k);

            if (m.matches()) {

                int n = Integer.parseInt(m.group(1));

                if (n > max) max = n;
            }
        }
        nextNumericId = Math.max(max + 1, 1);

        return true;
    }

    /** DAO methods */
    @Override
    public Subscription[] getSubscriptions() throws IOException {
        synchronized (subscriptions) { return toArray(); }
    }

    @Override
    public Subscription[] findSubscriptions(String containsText) throws IOException {
        synchronized (subscriptions) { return toArray(containsText); }
    }

    @Override
    public Subscription getSubscription(String id) throws IOException {
        synchronized (subscriptions) { return subscriptions.get(id); }
    }

    @Override
    public Subscription createSubscription(Subscription subscription) throws IOException {
        synchronized (subscriptions) {
            
            // Server assigns ID if missing
            if (subscription.getId() == null || subscription.getId().isBlank()) {

                subscription.setId("sub-" + (nextNumericId++));// -> "sub-1", "sub-2", ...

            } else {

                // If a client-sent ID comes in numeric-only, normalize to "sub-<num>" (optional)
                Matcher mNumOnly = Pattern.compile("^(\\d+)$").matcher(subscription.getId());
                if (mNumOnly.matches()) {

                    subscription.setId(ID_PREFIX + mNumOnly.group(1));

                }
                // If it’s already "sub-###", we keep it; if it’s something else, you can also normalize or reject.
            }

            // Prevent duplicates

            if (subscriptions.containsKey(subscription.getId())) return null;

            subscriptions.put(subscription.getId(), subscription);
            save();
            return subscription;
        }
    }

    @Override
    public Subscription updateSubscription(Subscription subscription) throws IOException {
        synchronized (subscriptions) {
            if (subscription.getId() == null) return null;
            if (!subscriptions.containsKey(subscription.getId())) return null;
            subscriptions.put(subscription.getId(), subscription);
            save();
            return subscription;
        }
    }

    @Override
    public boolean deleteSubscription(String id) throws IOException {
        synchronized (subscriptions) {
            if (subscriptions.containsKey(id)) {
                subscriptions.remove(id);
                return save();
            }
            return false;
        }
    }

}
