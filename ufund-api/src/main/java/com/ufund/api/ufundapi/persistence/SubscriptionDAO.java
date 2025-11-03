package com.ufund.api.ufundapi.persistence;

import java.io.IOException;
import java.util.Optional;
import java.util.List;

import com.ufund.api.ufundapi.model.Subscription;

public class SubscriptionDAO {

    List<Subscription> findAll() throws IOException;

    Optional<Subscription> findById(String id) throws IOException;

    Subscription save(Subscription sub) throws IOException;   // create or update

    boolean delete(String id) throws IOException;
    
}
