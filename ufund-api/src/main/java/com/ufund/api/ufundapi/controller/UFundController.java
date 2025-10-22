package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.UFund;
import com.ufund.api.ufundapi.persistence.UFundDAO;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * REST controller that handles HTTP requests related to {@link UFund} subscription resources.
 * <p>
 * Provides CRUD operations for subscriptions (UFunds). This controller delegates
 * all persistence logic to the {@link UFundDAO} layer.
 * </p>
 *
 * <h2>Supported Endpoints</h2>
 * <ul>
 *   <li>GET /subscriptions — Retrieve all subscriptions</li>
 *   <li>GET /subscriptions/{id} — Retrieve a specific subscription by ID</li>
 *   <li>GET /subscriptions/search?q=term — Search subscriptions by name or description</li>
 *   <li>POST /subscriptions — Create a new subscription</li>
 *   <li>PUT /subscriptions/{id} — Update an existing subscription</li>
 *   <li>DELETE /subscriptions/{id} — Delete a subscription by ID</li>
 * </ul>
 *
 * <h2>HTTP Status Codes</h2>
 * <ul>
 *   <li>200 OK — Successful retrieval or update</li>
 *   <li>201 CREATED — Successfully created a new subscription</li>
 *   <li>204 NO CONTENT — Successfully deleted a subscription</li>
 *   <li>404 NOT FOUND — Subscription not found</li>
 *   <li>500 INTERNAL SERVER ERROR — Any I/O or persistence layer error</li>
 * </ul>
 */
@RestController
@RequestMapping("/subscriptions")
public class UFundController {
    private static final Logger LOG = Logger.getLogger(UFundController.class.getName());
    private final UFundDAO ufundDao;

    /**
     * Constructs a new {@code UFundController} with the specified data access object.
     *
     * @param ufundDao the {@link UFundDAO} implementation used for persistence
     */
    public UFundController(UFundDAO ufundDao) {
        this.ufundDao = ufundDao;
    }

    /**
     * Retrieves all existing {@link UFund} subscriptions.
     *
     * @return HTTP 200 with an array of subscriptions, or HTTP 500 on server error
     */
    @GetMapping("")
    public ResponseEntity<UFund[]> getSubscriptions() {
        try {
            return new ResponseEntity<>(ufundDao.getSubscriptions(), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves a single {@link UFund} subscription by its unique ID.
     *
     * @param id the subscription ID to retrieve
     * @return HTTP 200 with the subscription, 404 if not found, or 500 on server error
     */
    @GetMapping("/{id}")
    public ResponseEntity<UFund> getSubscription(@PathVariable String id) {
        try {
            UFund s = ufundDao.getSubscription(id);
            if (s == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(s, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Searches for {@link UFund} subscriptions that match the specified query string.
     *
     * @param q optional query parameter to search for matching subscriptions
     * @return HTTP 200 with an array of results, or 500 on server error
     */
    @GetMapping("/search")
    public ResponseEntity<UFund[]> searchSubscriptions(@RequestParam(name = "q", required = false) String q) {
        try {
            return new ResponseEntity<>(ufundDao.searchSubscriptions(q), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a new {@link UFund} subscription.
     *
     * @param subscription the subscription object to create
     * @return HTTP 201 with the created subscription, or 500 on server error
     */
    @PostMapping("")
    public ResponseEntity<UFund> createSubscription(@RequestBody UFund subscription) {
        try {
            UFund created = ufundDao.createSubscription(subscription);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Updates an existing {@link UFund} subscription by replacing its data.
     *
     * @param id           the ID of the subscription to update
     * @param subscription the new subscription data
     * @return HTTP 200 with the updated subscription, 404 if not found, or 500 on error
     */
    @PutMapping("/{id}")
    public ResponseEntity<UFund> updateSubscription(@PathVariable String id, @RequestBody UFund subscription) {
        try {
            subscription.setId(id);
            UFund updated = ufundDao.updateSubscription(subscription);
            if (updated == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a {@link UFund} subscription by its ID.
     *
     * @param id the ID of the subscription to delete
     * @return HTTP 204 if deleted, 404 if not found, or 500 on error
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable String id) {
        try {
            boolean deleted = ufundDao.deleteSubscription(id);
            return new ResponseEntity<>(deleted ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
