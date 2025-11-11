package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.model.Subscription;
import com.ufund.api.ufundapi.persistence.SubscriptionDAO;

@CrossOrigin(origins = {"http://localhost:4200","http://localhost:4000"})
@RestController
@RequestMapping("subscriptions")
/**
 * REST controller for managing {@link com.ufund.api.ufundapi.model.Subscription} resources.
 *
 * Exposes endpoints to list, search, fetch by id, create, update, and delete
 * subscription products. Certain operations are intended for admin usage.
 */
public class SubscriptionController {
    private static final Logger LOG = Logger.getLogger(SubscriptionController.class.getName());

    private final SubscriptionDAO subscriptionDao;

    /**
     * Creates a controller backed by the provided Subscription DAO.
     * @param subscriptionDao persistence gateway for subscriptions
     */
    public SubscriptionController(SubscriptionDAO subscriptionDao) {
        this.subscriptionDao = subscriptionDao;
    }

    // Helper and Admin
    /**
     * GET /subscriptions
     * Returns all subscriptions.
     */
    @GetMapping("")
    public ResponseEntity<Subscription[]> getSubscriptions() {
        LOG.info("GET /subscriptions");
        try {
            Subscription[] list = subscriptionDao.getSubscriptions();
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /subscriptions/?name={term}
     * Searches for subscriptions by case-insensitive name match. Trailing slash kept
     * for compatibility with existing clients.
     */
    @GetMapping("/")
    public ResponseEntity<Subscription[]> searchSubscriptions(@RequestParam String name) {
        LOG.info("GET /subscriptions/?name=" + name);
        try {
            Subscription[] list = subscriptionDao.findSubscriptions(name);
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "", params = "name")
    /** Delegates to {@link #searchSubscriptions(String)} for non-slash query style. */
    public ResponseEntity<Subscription[]> searchSubscriptionsNoSlash(@RequestParam String name) {
        return searchSubscriptions(name);
    }

    /**
     * GET /subscriptions/{id}
     * Fetch a single subscription by id.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Subscription> getSubscription(@PathVariable String id) {
        LOG.info("GET /subscriptions/" + id);
        try {
            Subscription s = subscriptionDao.getSubscription(id);
            if (s != null) return new ResponseEntity<>(s, HttpStatus.OK);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Admin
    /**
     * POST /subscriptions
     * Creates a new subscription. The DAO assigns the id (e.g., sub-###) when missing.
     * Returns 409 if a duplicate id would be created.
     */
    @PostMapping("")
    public ResponseEntity<Subscription> createSubscription(@RequestBody Subscription subscription) {
        LOG.info("POST /subscriptions " + subscription);
        try {

            // Let DAO assign the ID (sub-###). Do not pre-check id here.
            Subscription created = subscriptionDao.createSubscription(subscription);
            if (created == null) return new ResponseEntity<>(HttpStatus.CONFLICT);
            return new ResponseEntity<>(created, HttpStatus.CREATED);

    } catch (IOException e) {

        LOG.log(Level.SEVERE, e.getLocalizedMessage());
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        
        }
        
    }

    // Admin
    /**
     * PUT /subscriptions
     * Updates an existing subscription. Requires a non-blank id in the payload.
     * Returns 404 if the subscription does not exist, or 400 if id is blank.
     */
    @PutMapping("")
    public ResponseEntity<Subscription> updateSubscription(@RequestBody Subscription subscription) {
        LOG.info("PUT /subscriptions " + subscription);
        try {
            if (subscription.getId() == null || subscription.getId().isBlank()) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            Subscription updated = subscriptionDao.updateSubscription(subscription);
            if (updated != null) return new ResponseEntity<>(updated, HttpStatus.OK);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * DELETE /subscriptions/{id}
     * Deletes a subscription by id.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteSubscription(@PathVariable String id) {
        LOG.info("DELETE /subscriptions/" + id);
        try {
            boolean ok = subscriptionDao.deleteSubscription(id);
            return ok ? new ResponseEntity<>(HttpStatus.OK) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
