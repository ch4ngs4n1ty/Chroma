package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Subscription;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.SubscriptionDAO;
import com.ufund.api.ufundapi.persistence.UserDAO;

class UserControllerTest {

    private UserDAO userDao;
    private SubscriptionDAO subscriptionDao;
    private UserController controller;

    @BeforeEach
    void setup() {
        userDao = mock(UserDAO.class);
        subscriptionDao = mock(SubscriptionDAO.class);
        controller = new UserController(userDao, subscriptionDao);
    }

    private Subscription sub(String id, String name) {
        return new Subscription(id, name, Arrays.asList("Students"), "50/10", "U", 10.0, 5.0, false);
    }

    @Test
    void list_ok() throws IOException {
        User[] users = { new User() };
        when(userDao.getUsers()).thenReturn(users);
        ResponseEntity<User[]> res = controller.list();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(users, res.getBody());
    }

    @Test
    void list_io() throws IOException {
        when(userDao.getUsers()).thenThrow(IOException.class);
        ResponseEntity<User[]> res = controller.list();
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void get_ok() throws IOException {
        User u = new User();
        when(userDao.getUser("u1")).thenReturn(u);
        ResponseEntity<User> res = controller.get("u1");
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(u, res.getBody());
    }

    @Test
    void get_404() throws IOException {
        when(userDao.getUser("u1")).thenReturn(null);
        ResponseEntity<User> res = controller.get("u1");
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void get_io() throws IOException {
        when(userDao.getUser("u1")).thenThrow(IOException.class);
        ResponseEntity<User> res = controller.get("u1");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void search_ok() throws Exception {
        User[] users = { new User() };
        when(userDao.searchUsers("bob")).thenReturn(users);
        ResponseEntity<User[]> res = controller.search("bob");
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(users, res.getBody());
    }

    @Test
    void search_err() throws Exception {
        when(userDao.searchUsers("bob")).thenThrow(RuntimeException.class);
        ResponseEntity<User[]> res = controller.search("bob");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void create_ok() throws IOException {
        User in = new User();
        in.setUsername("alice");
        in.setEmail("a@example.com");
        when(userDao.getUsers()).thenReturn(new User[0]);
        when(userDao.createUser(in)).thenReturn(in);
        ResponseEntity<?> res = controller.create(in);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
    }

    @Test
    void create_conflict_reserved() {
        User in = new User();
        in.setUsername("admin");
        in.setEmail("x@example.com");
        ResponseEntity<?> res = controller.create(in);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void create_conflict_username_taken() throws IOException {
        User existing = new User();
        existing.setUsername("bob");
        existing.setEmail("old@example.com");
        User in = new User();
        in.setUsername("BOB");
        in.setEmail("new@example.com");
        when(userDao.getUsers()).thenReturn(new User[]{existing});
        ResponseEntity<?> res = controller.create(in);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void create_conflict_email_taken() throws IOException {
        User existing = new User();
        existing.setUsername("someone");
        existing.setEmail("a@example.com");
        User in = new User();
        in.setUsername("alice");
        in.setEmail("A@EXAMPLE.COM");
        when(userDao.getUsers()).thenReturn(new User[]{existing});
        ResponseEntity<?> res = controller.create(in);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void create_io() throws IOException {
        when(userDao.getUsers()).thenThrow(IOException.class);
        User in = new User();
        in.setUsername("z");
        ResponseEntity<?> res = controller.create(in);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void patch_ok() throws IOException {
        User current = new User();
        current.setId("1");
        current.setUsername("old");
        current.setEmail("old@x.com");
        when(userDao.getUser("1")).thenReturn(current);
        when(userDao.getUsers()).thenReturn(new User[]{current});
        when(userDao.updateUser(current)).thenReturn(current);
        Map<String,Object> patch = Map.of("email","new@x.com");
        ResponseEntity<?> res = controller.patch("1", patch);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void patch_404() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);
        ResponseEntity<?> res = controller.patch("1", Map.of());
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void patch_conflict_reserved() throws IOException {
        User current = new User();
        current.setId("1");
        current.setUsername("bob");
        when(userDao.getUser("1")).thenReturn(current);
        when(userDao.getUsers()).thenReturn(new User[]{current});
        Map<String,Object> patch = Map.of("username","admin");
        ResponseEntity<?> res = controller.patch("1", patch);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void patch_conflict_username() throws IOException {
        User current = new User();
        current.setId("1");
        current.setUsername("me");
        User other = new User();
        other.setId("2");
        other.setUsername("taken");
        when(userDao.getUser("1")).thenReturn(current);
        when(userDao.getUsers()).thenReturn(new User[]{current, other});
        Map<String,Object> patch = Map.of("username","TaKeN");
        ResponseEntity<?> res = controller.patch("1", patch);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void patch_conflict_email() throws IOException {
        User current = new User();
        current.setId("1");
        current.setEmail("mine@x.com");
        User other = new User();
        other.setId("2");
        other.setEmail("dup@x.com");
        when(userDao.getUser("1")).thenReturn(current);
        when(userDao.getUsers()).thenReturn(new User[]{current, other});
        Map<String,Object> patch = Map.of("email","DUP@x.com");
        ResponseEntity<?> res = controller.patch("1", patch);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void patch_io() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);
        ResponseEntity<?> res = controller.patch("1", Map.of());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void put_ok() throws IOException {
        User u = new User();
        u.setId("1");
        u.setUsername("bob");
        u.setEmail("b@x.com");
        when(userDao.getUsers()).thenReturn(new User[]{u});
        when(userDao.updateUser(u)).thenReturn(u);
        ResponseEntity<?> res = controller.put("1", u);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void put_404() throws IOException {
        User u = new User();
        u.setId("1");
        u.setUsername("bob");
        when(userDao.getUsers()).thenReturn(new User[]{});
        when(userDao.updateUser(u)).thenReturn(null);
        ResponseEntity<?> res = controller.put("1", u);
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void put_conflict_reserved() {
        User u = new User();
        u.setUsername("admin");
        ResponseEntity<?> res = controller.put("1", u);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void put_conflict_username() throws IOException {
        User other = new User();
        other.setId("2");
        other.setUsername("taken");
        User in = new User();
        in.setUsername("TaKeN");
        when(userDao.getUsers()).thenReturn(new User[]{other});
        ResponseEntity<?> res = controller.put("1", in);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void put_conflict_email() throws IOException {
        User other = new User();
        other.setId("2");
        other.setEmail("dup@x.com");
        User in = new User();
        in.setEmail("DUP@x.com");
        when(userDao.getUsers()).thenReturn(new User[]{other});
        ResponseEntity<?> res = controller.put("1", in);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
    }

    @Test
    void put_io() throws IOException {
        when(userDao.getUsers()).thenThrow(IOException.class);
        User in = new User();
        in.setUsername("z");
        ResponseEntity<?> res = controller.put("1", in);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void delete_no_content() throws IOException {
        when(userDao.deleteUser("1")).thenReturn(true);
        ResponseEntity<Void> res = controller.delete("1");
        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
    }

    @Test
    void delete_404() throws IOException {
        when(userDao.deleteUser("1")).thenReturn(false);
        ResponseEntity<Void> res = controller.delete("1");
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void delete_io() throws IOException {
        when(userDao.deleteUser("1")).thenThrow(IOException.class);
        ResponseEntity<Void> res = controller.delete("1");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void cart_get_ok() throws IOException {
        ShoppingCart cart = new ShoppingCart();
        User u = new User();
        u.setShoppingCart(cart);
        when(userDao.getUser("1")).thenReturn(u);
        ResponseEntity<?> res = controller.getShoppingCart("1");
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(cart, res.getBody());
    }

    @Test
    void cart_get_404() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);
        ResponseEntity<?> res = controller.getShoppingCart("1");
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void cart_get_io() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);
        ResponseEntity<?> res = controller.getShoppingCart("1");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void cart_set_ok() throws IOException {
        User u = new User();
        when(userDao.getUser("1")).thenReturn(u);
        ShoppingCart cart = new ShoppingCart();
        ResponseEntity<?> res = controller.setShoppingCart("1", cart);
        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
    }

    @Test
    void cart_set_404() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);
        ResponseEntity<?> res = controller.setShoppingCart("1", new ShoppingCart());
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void cart_set_io() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);
        ResponseEntity<?> res = controller.setShoppingCart("1", new ShoppingCart());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void cart_add_ok() throws IOException {
        User u = new User();
        u.setShoppingCart(new ShoppingCart());
        when(userDao.getUser("1")).thenReturn(u);
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        ResponseEntity<?> res = controller.addToShoppingCart("1", item);
        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
    }

    @Test
    void cart_add_404() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        ResponseEntity<?> res = controller.addToShoppingCart("1", item);
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void cart_add_io() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        ResponseEntity<?> res = controller.addToShoppingCart("1", item);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void cart_remove_ok() throws IOException {
        User u = new User();
        u.setShoppingCart(new ShoppingCart());
        when(userDao.getUser("1")).thenReturn(u);
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        ResponseEntity<?> res = controller.removeFromShoppingCart("1", item);
        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
    }

    @Test
    void cart_remove_404() throws IOException {
        when(userDao.getUser("1")).thenReturn(null);
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        ResponseEntity<?> res = controller.removeFromShoppingCart("1", item);
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void cart_remove_io() throws IOException {
        when(userDao.getUser("1")).thenThrow(IOException.class);
        Need item = new Need("Router", 49.0, 1, 10, "hardware");
        ResponseEntity<?> res = controller.removeFromShoppingCart("1", item);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }
        /* ---------------- GET /users/{id}/subscription ---------------- */

    @Test
    void getUserSubscription_ok() throws IOException {
        User u = new User();
        u.setId("u1");
        u.setSubscriptionId("sub-1");
        when(userDao.getUser("u1")).thenReturn(u);
        Subscription s = sub("sub-1", "Basic");
        when(subscriptionDao.getSubscription("sub-1")).thenReturn(s);

        ResponseEntity<Subscription> res = controller.getUserSubscription("u1");

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(s, res.getBody());
    }

    @Test
    void getUserSubscription_userNotFound() throws IOException {
        when(userDao.getUser("missing")).thenReturn(null);

        ResponseEntity<Subscription> res = controller.getUserSubscription("missing");

        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void getUserSubscription_noCurrentPlan_returns204() throws IOException {
        User u = new User();
        u.setId("u1");
        u.setSubscriptionId(null); // no plan
        when(userDao.getUser("u1")).thenReturn(u);

        ResponseEntity<Subscription> res = controller.getUserSubscription("u1");

        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
    }

    @Test
    void getUserSubscription_danglingPlanId_returns204() throws IOException {
        User u = new User();
        u.setId("u1");
        u.setSubscriptionId("sub-zzz");
        when(userDao.getUser("u1")).thenReturn(u);
        when(subscriptionDao.getSubscription("sub-zzz")).thenReturn(null);

        ResponseEntity<Subscription> res = controller.getUserSubscription("u1");

        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
    }

    @Test
    void getUserSubscription_ioError() throws IOException {
        when(userDao.getUser("u1")).thenThrow(new IOException("boom"));

        ResponseEntity<Subscription> res = controller.getUserSubscription("u1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    /* ---------------- PUT /users/{id}/subscription?planId=... ---------------- */

    @Test
    void assignSubscription_ok() throws IOException {
        User u = new User();
        u.setId("u1");
        when(userDao.getUser("u1")).thenReturn(u);

        Subscription plan = sub("sub-5", "Plus");
        when(subscriptionDao.getSubscription("sub-5")).thenReturn(plan);

        ResponseEntity<Subscription> res = controller.assignSubscription("u1", "sub-5");

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(plan, res.getBody());
        // ensure we saved the change
        verify(userDao, times(1)).updateUser(argThat(saved -> "sub-5".equals(saved.getSubscriptionId())));
    }

    @Test
    void assignSubscription_userNotFound() throws IOException {
        when(userDao.getUser("missing")).thenReturn(null);

        ResponseEntity<Subscription> res = controller.assignSubscription("missing", "sub-1");

        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void assignSubscription_planNotFound_badRequest() throws IOException {
        User u = new User();
        u.setId("u1");
        when(userDao.getUser("u1")).thenReturn(u);
        when(subscriptionDao.getSubscription("nope")).thenReturn(null);

        ResponseEntity<Subscription> res = controller.assignSubscription("u1", "nope");

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        verify(userDao, times(0)).updateUser(any());
    }

    @Test
    void assignSubscription_ioOnLookupUser() throws IOException {
        when(userDao.getUser("u1")).thenThrow(new IOException("io"));

        ResponseEntity<Subscription> res = controller.assignSubscription("u1", "sub-1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void assignSubscription_ioOnLookupPlan() throws IOException {
        User u = new User();
        u.setId("u1");
        when(userDao.getUser("u1")).thenReturn(u);
        when(subscriptionDao.getSubscription("sub-1")).thenThrow(new IOException("io"));

        ResponseEntity<Subscription> res = controller.assignSubscription("u1", "sub-1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void assignSubscription_ioOnUpdateUser() throws IOException {
        User u = new User();
        u.setId("u1");
        when(userDao.getUser("u1")).thenReturn(u);
        when(subscriptionDao.getSubscription("sub-1")).thenReturn(sub("sub-1", "Basic"));
        doThrow(new IOException("save-fail")).when(userDao).updateUser(any(User.class));

        ResponseEntity<Subscription> res = controller.assignSubscription("u1", "sub-1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    /* ---------------- DELETE /users/{id}/subscription ---------------- */

    @Test
    void cancelSubscription_noContent() throws IOException {
        User u = new User();
        u.setId("u1");
        u.setSubscriptionId("sub-2");
        when(userDao.getUser("u1")).thenReturn(u);

        ResponseEntity<Void> res = controller.cancelSubscription("u1");

        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
        verify(userDao, times(1)).updateUser(argThat(saved -> saved.getSubscriptionId() == null));
    }

    @Test
    void cancelSubscription_userNotFound() throws IOException {
        when(userDao.getUser("missing")).thenReturn(null);

        ResponseEntity<Void> res = controller.cancelSubscription("missing");

        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void cancelSubscription_io() throws IOException {
        when(userDao.getUser("u1")).thenThrow(new IOException("io"));

        ResponseEntity<Void> res = controller.cancelSubscription("u1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }
}
