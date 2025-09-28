package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.UFund;
import com.ufund.api.ufundapi.persistence.UFundDAO;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/subscriptions")
public class UFundController {
    private static final Logger LOG = Logger.getLogger(UFundController.class.getName());
    private final UFundDAO ufundDao;

    public UFundController(UFundDAO ufundDao) {
        this.ufundDao = ufundDao;
    }

    @GetMapping("")
    public ResponseEntity<UFund[]> getSubscriptions() {
        try {
            return new ResponseEntity<>(ufundDao.getSubscriptions(), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UFund> getSubscription(@PathVariable String id) {
        try {
            UFund s = ufundDao.getSubscription(id);
            if (s == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(s, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<UFund[]> searchSubscriptions(@RequestParam(name = "q", required = false) String q) {
        try {
            return new ResponseEntity<>(ufundDao.searchSubscriptions(q), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<UFund> updateSubscription(@PathVariable String id, @RequestBody UFund subscription) {
        try {
            subscription.setId(id);
            UFund updated = ufundDao.updateSubscription(subscription);
            if (updated == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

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
