package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.UserDAO;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger LOG = Logger.getLogger(UserController.class.getName());
    private final UserDAO userDao;

    public UserController(UserDAO userDao) {
        this.userDao = userDao;
    }

    @GetMapping("")
    public ResponseEntity<User[]> list() {
        try {
            return new ResponseEntity<>(userDao.getUsers(), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable String id) {
        try {
            User u = userDao.getUser(id);
            if (u == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(u, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<User[]> search(@RequestParam(name="q", required=false) String q) {
        try {
            return new ResponseEntity<>(userDao.searchUsers(q), HttpStatus.OK);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("")
    public ResponseEntity<User> create(@RequestBody User user) {
        try {
            return new ResponseEntity<>(userDao.createUser(user), HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Allow both PATCH (partial) and PUT (full) to keep it flexible
    @PatchMapping("/{id}")
    public ResponseEntity<User> patch(@PathVariable String id, @RequestBody Map<String,Object> patch) {
        try {
            User current = userDao.getUser(id);
            if (current == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);

            if (patch.containsKey("username")) current.setUsername((String) patch.get("username"));
            if (patch.containsKey("email")) current.setEmail((String) patch.get("email"));
            if (patch.containsKey("password")) current.setPassword((String) patch.get("password"));
            if (patch.containsKey("role")) current.setRole((String) patch.get("role"));

            return new ResponseEntity<>(userDao.updateUser(current), HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> put(@PathVariable String id, @RequestBody User user) {
        try {
            user.setId(id);
            User updated = userDao.updateUser(user);
            if (updated == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        try {
            return new ResponseEntity<>(userDao.deleteUser(id) ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
