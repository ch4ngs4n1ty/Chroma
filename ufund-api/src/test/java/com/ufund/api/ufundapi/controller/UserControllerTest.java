package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.UserDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    private UserDAO userDao;
    private UserController controller;

    @BeforeEach
    void setup() {
        userDao = mock(UserDAO.class);
        controller = new UserController(userDao);
    }

    @Test
    void testListSuccess() throws IOException {
        User[] users = { new User() };
        when(userDao.getUsers()).thenReturn(users);

        ResponseEntity<User[]> response = controller.list();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(users, response.getBody());
    }

    @Test
    void testListIOException() throws IOException {
        when(userDao.getUsers()).thenThrow(IOException.class);

        ResponseEntity<User[]> response = controller.list();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testGetFound() throws IOException {
        User user = new User();
        when(userDao.getUser("1")).thenReturn(user);

        ResponseEntity<User> response = controller.get("1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(user, response.getBody());
    }

    @Test
    void testGetNotFound() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);

        ResponseEntity<User> response = controller.get("1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetIOException() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);

        ResponseEntity<User> response = controller.get("1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testSearchSuccess() throws Exception {
        User[] users = { new User() };
        when(userDao.searchUsers("bob")).thenReturn(users);

        ResponseEntity<User[]> response = controller.search("bob");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(users, response.getBody());
    }

    @Test
    void testSearchException() throws Exception {
        when(userDao.searchUsers("bob")).thenThrow(RuntimeException.class);

        ResponseEntity<User[]> response = controller.search("bob");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testCreateSuccess() throws IOException {
        User user = new User();
        user.setUsername("alice");
        user.setEmail("a@example.com");
        when(userDao.getUsers()).thenReturn(new User[0]);
        when(userDao.createUser(user)).thenReturn(user);

        ResponseEntity<?> response = controller.create(user);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void testCreateReservedAdmin() throws IOException {
        User user = new User();
        user.setUsername("admin");
        user.setEmail("x@example.com");

        ResponseEntity<?> response = controller.create(user);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void testCreateDuplicateUsername() throws IOException {
        User existing = new User();
        existing.setUsername("bob");
        existing.setEmail("old@example.com");

        User user = new User();
        user.setUsername("bob");
        user.setEmail("new@example.com");

        when(userDao.getUsers()).thenReturn(new User[]{ existing });

        ResponseEntity<?> response = controller.create(user);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void testCreateIOException() throws IOException {
        when(userDao.getUsers()).thenThrow(IOException.class);
        User user = new User();
        user.setUsername("x");

        ResponseEntity<?> response = controller.create(user);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testPatchSuccess() throws IOException {
        User current = new User();
        current.setId("1");
        current.setUsername("old");
        current.setEmail("old@x.com");
        when(userDao.getUser("1")).thenReturn(current);
        when(userDao.getUsers()).thenReturn(new User[]{ current });
        when(userDao.updateUser(current)).thenReturn(current);

        Map<String, Object> patch = Map.of("email", "new@x.com");

        ResponseEntity<?> response = controller.patch("1", patch);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testPatchNotFound() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);

        ResponseEntity<?> response = controller.patch("1", Map.of());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testPatchReservedAdmin() throws IOException {
        User current = new User();
        current.setId("1");
        current.setUsername("bob");
        when(userDao.getUser("1")).thenReturn(current);
        when(userDao.getUsers()).thenReturn(new User[]{ current });

        Map<String, Object> patch = Map.of("username", "admin");

        ResponseEntity<?> response = controller.patch("1", patch);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void testPatchIOException() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);

        ResponseEntity<?> response = controller.patch("1", Map.of());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testPutSuccess() throws IOException {
        User user = new User();
        user.setId("1");
        user.setUsername("bob");
        user.setEmail("b@x.com");

        when(userDao.getUsers()).thenReturn(new User[]{ user });
        when(userDao.updateUser(user)).thenReturn(user);

        ResponseEntity<?> response = controller.put("1", user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testPutNotFound() throws IOException {
        User user = new User();
        user.setId("1");
        user.setUsername("bob");

        when(userDao.getUsers()).thenReturn(new User[]{});
        when(userDao.updateUser(user)).thenReturn(null);

        ResponseEntity<?> response = controller.put("1", user);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testPutReservedAdmin() throws IOException {
        User user = new User();
        user.setUsername("admin");

        ResponseEntity<?> response = controller.put("1", user);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void testPutIOException() throws IOException {
        when(userDao.getUsers()).thenThrow(IOException.class);

        User user = new User();
        user.setUsername("bob");

        ResponseEntity<?> response = controller.put("1", user);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testDeleteSuccess() throws IOException {
        when(userDao.deleteUser("1")).thenReturn(true);

        ResponseEntity<Void> response = controller.delete("1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void testDeleteNotFound() throws IOException {
        when(userDao.deleteUser("1")).thenReturn(false);

        ResponseEntity<Void> response = controller.delete("1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testDeleteIOException() throws IOException {
        when(userDao.deleteUser("1")).thenThrow(IOException.class);

        ResponseEntity<Void> response = controller.delete("1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testGetShoppingCartSuccess() throws IOException {
        ShoppingCart cart = new ShoppingCart();
        User user = new User();
        user.setShoppingCart(cart);

        when(userDao.getUser("1")).thenReturn(user);

        ResponseEntity<?> response = controller.getShoppingCart("1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(cart, response.getBody());
    }

    @Test
    void testGetShoppingCartNotFound() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);

        ResponseEntity<?> response = controller.getShoppingCart("1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetShoppingCartIOException() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);

        ResponseEntity<?> response = controller.getShoppingCart("1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testSetShoppingCartSuccess() throws IOException {
        User user = new User();
        when(userDao.getUser("1")).thenReturn(user);

        ShoppingCart cart = new ShoppingCart();

        ResponseEntity<?> response = controller.setShoppingCart("1", cart);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void testSetShoppingCartNotFound() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);

        ResponseEntity<?> response = controller.setShoppingCart("1", new ShoppingCart());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testSetShoppingCartIOException() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);

        ResponseEntity<?> response = controller.setShoppingCart("1", new ShoppingCart());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testAddToShoppingCartSuccess() throws IOException {
        User user = new User();
        user.setShoppingCart(new ShoppingCart());
        when(userDao.getUser("1")).thenReturn(user);

        Need item = mock(Need.class);

        ResponseEntity<?> response = controller.addToShoppingCart("1", item);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void testAddToShoppingCartNotFound() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);
        Need item = mock(Need.class);

        ResponseEntity<?> response = controller.addToShoppingCart("1", item);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testAddToShoppingCartIOException() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);
        Need item = mock(Need.class);

        ResponseEntity<?> response = controller.addToShoppingCart("1", item);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testRemoveFromShoppingCartSuccess() throws IOException {
        User user = new User();
        Need item = mock(Need.class);
        user.setShoppingCart(new ShoppingCart());
        when(userDao.getUser("1")).thenReturn(user);

        ResponseEntity<?> response = controller.removeFromShoppingCart("1", item);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void testRemoveFromShoppingCartNotFound() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);
        Need item = mock(Need.class);

        ResponseEntity<?> response = controller.removeFromShoppingCart("1", item);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testRemoveFromShoppingCartIOException() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);
        Need item = mock(Need.class);

        ResponseEntity<?> response = controller.removeFromShoppingCart("1", item);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
