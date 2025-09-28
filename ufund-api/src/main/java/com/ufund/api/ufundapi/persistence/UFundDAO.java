package com.ufund.api.ufundapi.persistence;

import java.io.IOException;
import com.ufund.api.ufundapi.model.UFund;

/**
 * Data Access Object for UFund subscriptions.
 */
public interface UFundDAO {
    UFund[] getSubscriptions() throws IOException;

    UFund getSubscription(String id) throws IOException;

    UFund[] searchSubscriptions(String containsText) throws IOException;

    UFund createSubscription(UFund subscription) throws IOException;

    UFund updateSubscription(UFund subscription) throws IOException;

    boolean deleteSubscription(String id) throws IOException;
}
