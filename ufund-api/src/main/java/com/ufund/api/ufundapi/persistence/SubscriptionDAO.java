package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.Subscription;

/**
 * Defines the persistence contract for {@link Subscription} entities.
 */
public interface SubscriptionDAO {

    /** Returns all subscriptions. */
    Subscription[] getSubscriptions() throws IOException;

    /**
     * Finds subscriptions whose name contains the provided text (case-insensitive).
     * @param containsText search term (may be empty to return all)
     */
    Subscription[] findSubscriptions(String containsText) throws IOException; // search by name

    /** Retrieves a subscription by its id, or null if not found. */
    Subscription getSubscription(String id) throws IOException;

    /** Creates a new subscription; implementors may assign an id if missing. */
    Subscription createSubscription(Subscription subscription) throws IOException;

    /** Updates an existing subscription; returns null if not found. */
    Subscription updateSubscription(Subscription subscription) throws IOException;

    /** Deletes a subscription by id; returns true if it existed and was removed. */
    boolean deleteSubscription(String id) throws IOException;
    
}
