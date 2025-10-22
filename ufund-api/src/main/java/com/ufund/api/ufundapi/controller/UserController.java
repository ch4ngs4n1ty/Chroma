package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.UserDAO;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger LOG = Logger.getLogger(UserController.class.getName());
    private final UserDAO userDao;

    public UserController(UserDAO userDao) { this.userDao = userDao; }

    @GetMapping("")
    public ResponseEntity<User[]> list() {
        try { return new ResponseEntity<>(userDao.getUsers(), HttpStatus.OK); }
        catch (IOException e) { LOG.log(Level.SEVERE, e.getMessage()); return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); }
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
        try { return new ResponseEntity<>(userDao.searchUsers(q), HttpStatus.OK); }
        catch (Exception e) { LOG.log(Level.SEVERE, e.getMessage()); return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); }
    }

    @PostMapping("")
    public ResponseEntity<?> create(@RequestBody User user) {
        try {
            // Normalize
            String username = user.getUsername() == null ? "" : user.getUsername().trim();
            String email = user.getEmail() == null ? "" : user.getEmail().trim();

            // 1) Reserved username
            if ("admin".equalsIgnoreCase(username)) {
                return conflict("Username 'admin' is reserved.");
            }

            // 2) Uniqueness checks (case-insensitive)
            for (User existing : userDao.getUsers()) {
                if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(username)) {
                    return conflict("Username is already taken.");
                }
                if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(email)) {
                    return conflict("Email is already in use.");
                }
            }

            // proceed
            user.setUsername(username);
            user.setEmail(email);
            User created = userDao.createUser(user);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patch(@PathVariable String id, @RequestBody Map<String,Object> patch) {
        try {
            User current = userDao.getUser(id);
            if (current == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);

            String newUsername = current.getUsername();
            String newEmail = current.getEmail();

            if (patch.containsKey("username")) newUsername = String.valueOf(patch.get("username")).trim();
            if (patch.containsKey("email")) newEmail = String.valueOf(patch.get("email")).trim();

            // Reserved username
            if ("admin".equalsIgnoreCase(newUsername)) {
                return conflict("Username 'admin' is reserved.");
            }

            // Uniqueness checks against other users
            for (User existing : userDao.getUsers()) {
                if (existing.getId() == null || existing.getId().equals(id)) continue;
                if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(newUsername)) {
                    return conflict("Username is already taken.");
                }
                if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(newEmail)) {
                    return conflict("Email is already in use.");
                }
            }

            // apply fields
            if (patch.containsKey("username")) current.setUsername(newUsername);
            if (patch.containsKey("email")) current.setEmail(newEmail);
            if (patch.containsKey("password")) current.setPassword(String.valueOf(patch.get("password")));
            if (patch.containsKey("role")) current.setRole(String.valueOf(patch.get("role")));

            User updated = userDao.updateUser(current);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> put(@PathVariable String id, @RequestBody User user) {
        try {
            // Reserved username
            if (user.getUsername() != null && "admin".equalsIgnoreCase(user.getUsername().trim())) {
                return conflict("Username 'admin' is reserved.");
            }
            // Uniqueness checks
            String targetUsername = user.getUsername() == null ? "" : user.getUsername().trim();
            String targetEmail = user.getEmail() == null ? "" : user.getEmail().trim();

            for (User existing : userDao.getUsers()) {
                if (existing.getId() == null || existing.getId().equals(id)) continue;
                if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(targetUsername)) {
                    return conflict("Username is already taken.");
                }
                if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(targetEmail)) {
                    return conflict("Email is already in use.");
                }
            }

            user.setId(id);
            user.setUsername(targetUsername);
            user.setEmail(targetEmail);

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
        try { return new ResponseEntity<>(userDao.deleteUser(id) ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND); }
        catch (IOException e) { LOG.log(Level.SEVERE, e.getMessage()); return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); }
    }

    private ResponseEntity<Map<String,String>> conflict(String msg) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", msg));
    }
}
