package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.UFund;
import com.ufund.api.ufundapi.persistence.NeedsDAO;
import com.ufund.api.ufundapi.persistence.UFundDAO;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/needs")
public class NeedsController {
    private static final Logger LOG = Logger.getLogger(NeedsController.class.getName());
    private final NeedsDAO needsDao;
    private final UFundDAO subsDao; // to bundle Need+Subscription

    public NeedsController(NeedsDAO needsDao, UFundDAO subsDao) {
        this.needsDao = needsDao;
        this.subsDao = subsDao;
    }

    @GetMapping("")
    public ResponseEntity<Need[]> list() {
        try { return new ResponseEntity<>(needsDao.getNeeds(), HttpStatus.OK); }
        catch (IOException e) { LOG.log(Level.SEVERE, e.getMessage()); return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id, @RequestParam(required=false) String expand) {
        try {
            Need n = needsDao.getNeed(id);
            if (n == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            if (!"subscription".equalsIgnoreCase(expand) || n.getSubscriptionId() == null) return new ResponseEntity<>(n, HttpStatus.OK);
            UFund s = subsDao.getSubscription(n.getSubscriptionId());
            return new ResponseEntity<>(Map.of("need", n, "subscription", s), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<Need[]> search(@RequestParam(name="q", required=false) String q) {
        try { return new ResponseEntity<>(needsDao.searchNeeds(q), HttpStatus.OK); }
        catch (Exception e) { LOG.log(Level.SEVERE, e.getMessage()); return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); }
    }

    @PostMapping("")
    public ResponseEntity<Need> create(@RequestBody Need need) {
        try { return new ResponseEntity<>(needsDao.createNeed(need), HttpStatus.CREATED); }
        catch (IOException e) { LOG.log(Level.SEVERE, e.getMessage()); return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); }
    }

    // Allow both PATCH (partial) and PUT (full) to keep it flexible
    @PatchMapping("/{id}")
    public ResponseEntity<Need> patch(@PathVariable String id, @RequestBody Map<String,Object> patch) {
        try {
            Need current = needsDao.getNeed(id);
            if (current == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            if (patch.containsKey("name")) current.setName((String) patch.get("name"));
            if (patch.containsKey("type")) current.setType((String) patch.get("type"));
            if (patch.containsKey("cost_usd")) current.setCostUsd(Double.parseDouble(patch.get("cost_usd").toString()));
            if (patch.containsKey("quantity")) current.setQuantity(Integer.parseInt(patch.get("quantity").toString()));
            if (patch.containsKey("subscription_id")) current.setSubscriptionId((String) patch.get("subscription_id"));
            return new ResponseEntity<>(needsDao.updateNeed(current), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Need> put(@PathVariable String id, @RequestBody Need need) {
        try {
            need.setId(id);
            Need updated = needsDao.updateNeed(need);
            if (updated == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        try { return new ResponseEntity<>(needsDao.deleteNeed(id) ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND); }
        catch (IOException e) { LOG.log(Level.SEVERE, e.getMessage()); return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); }
    }
}
