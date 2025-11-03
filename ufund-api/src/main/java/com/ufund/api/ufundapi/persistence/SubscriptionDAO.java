package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.Subscription;

public interface SubscriptionDAO {

    Subscription[] getSubscriptions() throws IOException;

    Subscription[] findSubscriptions(String containsText) throws IOException; // search by name

    Subscription getSubscription(String id) throws IOException;

    Subscription createSubscription(Subscription subscription) throws IOException;

    Subscription updateSubscription(Subscription subscription) throws IOException;

    boolean deleteSubscription(String id) throws IOException;
    
}
