package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.UFund;
import com.ufund.api.ufundapi.persistence.NeedsDAO;
import com.ufund.api.ufundapi.persistence.UFundDAO;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * REST controller that handles HTTP requests related to {@link Need} resources.
 * <p>
 * Provides CRUD operations for Needs and optionally expands data to include linked
 * {@link UFund} subscription objects. The controller delegates all persistence logic
 * to {@link NeedsDAO} and {@link UFundDAO}.
 * </p>
 *
 * <h2>Supported Endpoints</h2>
 * <ul>
 *   <li>GET /needs — List all needs</li>
 *   <li>GET /needs/{id} — Retrieve a specific need (optionally expanding its subscription)</li>
 *   <li>GET /needs/search?q=term — Search needs by text</li>
 *   <li>POST /needs — Create a new need</li>
 *   <li>PATCH /needs/{id} — Partially update a need</li>
 *   <li>PUT /needs/{id} — Fully update (replace) a need</li>
 *   <li>DELETE /needs/{id} — Delete a need</li>
 * </ul>
 */
@RestController
@RequestMapping("/needs")
public class NeedsController {
    private static final Logger LOG = Logger.getLogger(NeedsController.class.getName());

    private final NeedsDAO needsDao;
    private final UFundDAO subsDao;

    /**
     * Constructs a {@code NeedsController} with the required DAOs.
     *
     * @param needsDao the data access object for {@link Need}
     * @param subsDao  the data access object for {@link UFund}
     */
    public NeedsController(NeedsDAO needsDao, UFundDAO subsDao) {
        this.needsDao = needsDao;
        this.subsDao = subsDao;
    }

    /**
     * Retrieves a list of all {@link Need} objects.
     *
     * @return HTTP 200 with an array of Needs, or 500 on server error
     */
    @GetMapping("")
    public ResponseEntity<Need[]> list() {
        try {
            return new ResponseEntity<>(needsDao.getNeeds(), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves a specific {@link Need} by its ID.
     * <p>
     * If the optional query parameter {@code expand=subscription} is provided,
     * the linked {@link UFund} subscription will also be included in the response.
     * </p>
     *
     * @param id     the ID of the need
     * @param expand optional query parameter ("subscription") to include related subscription
     * @return HTTP 200 with the Need or Need+Subscription map,
     *         404 if not found, or 500 on server error
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id, @RequestParam(required = false) String expand) {
        try {
            Need n = needsDao.getNeed(id);
            if (n == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);

            if (!"subscription".equalsIgnoreCase(expand) || n.getSubscriptionId() == null)
                return new ResponseEntity<>(n, HttpStatus.OK);

            UFund s = subsDao.getSubscription(n.getSubscriptionId());
            return new ResponseEntity<>(Map.of("need", n, "subscription", s), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Searches for {@link Need} objects whose names contain the provided text.
     *
     * @param q optional search query text
     * @return HTTP 200 with matching Needs, or 500 on server error
     */
    @GetMapping("/search")
    public ResponseEntity<Need[]> search(@RequestParam(name = "q", required = false) String q) {
        try {
            return new ResponseEntity<>(needsDao.searchNeeds(q), HttpStatus.OK);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a new {@link Need}.
     *
     * @param need the Need object to create
     * @return HTTP 201 with the created Need, or 500 on server error
     */
    @PostMapping("")
    public ResponseEntity<Need> create(@RequestBody Need need) {
        try {
            return new ResponseEntity<>(needsDao.createNeed(need), HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Partially updates an existing {@link Need}.
     * <p>
     * Only fields provided in the request body are modified.
     * </p>
     *
     * @param id    the ID of the need to patch
     * @param patch a map of fields and values to update
     * @return HTTP 200 with updated Need, 404 if not found, or 500 on error
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Need> patch(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        try {
            Need current = needsDao.getNeed(id);
            if (current == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);

            if (patch.containsKey("name"))
                current.setName((String) patch.get("name"));
            if (patch.containsKey("type"))
                current.setType((String) patch.get("type"));
            if (patch.containsKey("cost_usd"))
                current.setCostUsd(Double.parseDouble(patch.get("cost_usd").toString()));
            if (patch.containsKey("quantity"))
                current.setQuantity(Integer.parseInt(patch.get("quantity").toString()));
            if (patch.containsKey("subscription_id"))
                current.setSubscriptionId((String) patch.get("subscription_id"));

            return new ResponseEntity<>(needsDao.updateNeed(current), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Fully replaces an existing {@link Need} with the provided object.
     *
     * @param id   the ID of the need to update
     * @param need the new Need object to replace existing data
     * @return HTTP 200 with updated Need, 404 if not found, or 500 on error
     */
    @PutMapping("/{id}")
    public ResponseEntity<Need> put(@PathVariable String id, @RequestBody Need need) {
        try {
            need.setId(id);
            Need updated = needsDao.updateNeed(need);
            if (updated == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a {@link Need} by its ID.
     *
     * @param id the ID of the need to delete
     * @return HTTP 204 if deleted, 404 if not found, or 500 on error
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        try {
            return new ResponseEntity<>(needsDao.deleteNeed(id)
                    ? HttpStatus.NO_CONTENT
                    : HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
