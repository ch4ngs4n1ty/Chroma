package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ufund.api.ufundapi.model.Bundle;
import com.ufund.api.ufundapi.persistence.BundleDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import com.ufund.api.ufundapi.model.Need;

@CrossOrigin(origins = {"http://localhost:4200","http://localhost:4000"})
@RestController
@RequestMapping("bundles")
/**
 * REST controller exposing CRUD endpoints for {@link com.ufund.api.ufundapi.model.Bundle} resources.
 *
 * Responsibilities:
 * - List/search bundles
 * - Fetch a bundle by id
 * - Create/update/delete bundles (admin scenarios)
 * - Populate computed fields (e.g., total cost) for convenience
 */
public class BundleController {
    private static final Logger LOG = Logger.getLogger(BundleController.class.getName());
    private final BundleDAO bundleDao;
    private final NeedDAO needDao;

    /**
     * Creates a controller backed by the provided DAOs.
     * @param bundleDao persistence gateway for bundles
     * @param needDao persistence gateway for needs (used to compute total cost)
     */
    public BundleController(BundleDAO bundleDao, NeedDAO needDao) {
        this.bundleDao = bundleDao;
        this.needDao = needDao;
    }

    /**
     * GET /bundles
     * Returns all bundles. For each bundle, computes and attaches {@code totalCostUsd}.
     */
    @GetMapping("")
    public ResponseEntity<Bundle[]> getBundles() {
        LOG.info("GET /bundles");
        try {
            Bundle[] list = bundleDao.getBundles();
            // Compute total cost for convenience
            if (list != null) for (Bundle b : list) computeTotalCost(b);
            return new ResponseEntity<Bundle[]>(list, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /bundles/?name={term}
     * Performs a case-insensitive search by bundle name.
     * Note: The trailing slash variant is preserved for compatibility with clients.
     */
    @GetMapping("/")
    public ResponseEntity<Bundle[]> searchBundles(@RequestParam String name) {
        LOG.info("GET /bundles/?name=" + name);
        try {
            Bundle[] list = bundleDao.findBundles(name);
            return new ResponseEntity<Bundle[]>(list, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Also support /bundles?name=term (no trailing slash) for parity with some clients
    @GetMapping(value = "", params = "name")
    /** Delegates to {@link #searchBundles(String)} for non-slash query style. */
    public ResponseEntity<Bundle[]> searchBundlesNoSlash(@RequestParam String name) {
        return searchBundles(name);
    }

    /**
     * GET /bundles/{id}
     * Returns a single bundle by id. If the bundle exists, populates {@code totalCostUsd}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Bundle> getBundle(@PathVariable String id) {
        LOG.info("GET /bundles/" + id);
        try {
            Bundle b = bundleDao.getBundle(id);
            if (b != null) computeTotalCost(b);
            if (b != null) return new ResponseEntity<Bundle>(b, HttpStatus.OK);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * POST /bundles
     * Creates a new bundle. Returns 409 if a bundle with the same id already exists.
     */
    @PostMapping("")
    public ResponseEntity<Bundle> createBundle(@RequestBody Bundle bundle) {
        LOG.info("POST /bundles " + bundle);
        try {
            if (bundleDao.getBundle(bundle.getId()) != null) {
                return new ResponseEntity<>(HttpStatus.CONFLICT);
            }
            Bundle created = bundleDao.createBundle(bundle);
            if (created != null) return new ResponseEntity<Bundle>(created, HttpStatus.CREATED);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PUT /bundles
     * Updates an existing bundle. Returns 404 if it does not exist.
     */
    @PutMapping("")
    public ResponseEntity<Bundle> updateBundle(@RequestBody Bundle bundle) {
        LOG.info("PUT /bundles " + bundle);
        try {
            Bundle updated = bundleDao.updateBundle(bundle);
            if (updated != null) return new ResponseEntity<Bundle>(updated, HttpStatus.OK);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * DELETE /bundles/{id}
     * Deletes a bundle by id. Returns 200 on success, 404 if not found.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteBundle(@PathVariable String id) {
        LOG.info("DELETE /bundles/" + id);
        try {
            boolean ok = bundleDao.deleteBundle(id);
            return ok ? new ResponseEntity<HttpStatus>(HttpStatus.OK) : new ResponseEntity<HttpStatus>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Computes and attaches a total cost for the provided bundle by summing the
     * costs of referenced needs. Errors are swallowed, leaving the field unset.
     */
    private void computeTotalCost(Bundle b) {
        try {
            double sum = 0.0;
            if (b.getNeedNames() != null) {
                for (String name : b.getNeedNames()) {
                    Need n = needDao.getNeed(name);
                    if (n != null) sum += n.getCost();
                }
            }
            b.setTotalCostUsd(sum);
        } catch (IOException e) {
            // ignore cost computation errors; leave as null
        }
    }
}
