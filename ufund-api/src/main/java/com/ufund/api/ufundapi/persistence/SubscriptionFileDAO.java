package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Subscription;

@Component
public class SubscriptionFileDAO implements SubscriptionDAO{
    
    private static final Logger LOG = Logger.getLogger(SubscriptionFileDAO.class.getName());

    private Map<String, Subscription> subscriptions; // keyed by id
    private final ObjectMapper objectMapper;
    private final String filename;

    public SubscriptionFileDAO(
            @Value("${subscriptions.file}") String filename,
            ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /** helpers */
    private Subscription[] toArray() { return toArray(null); }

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

    private boolean save() throws IOException {
        Subscription[] arr = toArray();
        objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filename), arr);
        return true;
    }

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
            if (subscription.getId() == null) return null;      // require id
            if (subscriptions.containsKey(subscription.getId())) return null; // conflict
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
