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
public class SubscriptionController {
    private static final Logger LOG = Logger.getLogger(SubscriptionController.class.getName());

    private final SubscriptionDAO subscriptionDao;

    public SubscriptionController(SubscriptionDAO subscriptionDao) {
        this.subscriptionDao = subscriptionDao;
    }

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
    public ResponseEntity<Subscription[]> searchSubscriptionsNoSlash(@RequestParam String name) {
        return searchSubscriptions(name);
    }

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

    @PostMapping("")
    public ResponseEntity<Subscription> createSubscription(@RequestBody Subscription subscription) {
        LOG.info("POST /subscriptions " + subscription);
        try {
            // prevent id conflict
            if (subscription.getId() == null || subscription.getId().isBlank()) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            if (subscriptionDao.getSubscription(subscription.getId()) != null) {
                return new ResponseEntity<>(HttpStatus.CONFLICT);
            }
            Subscription created = subscriptionDao.createSubscription(subscription);
            if (created != null) return new ResponseEntity<>(created, HttpStatus.CREATED);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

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
