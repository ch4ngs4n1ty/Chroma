package com.ufund.api.ufundapi.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@Tag("Persistence-tier")
public class UserApiFileDAOTest {

    @TempDir
    Path tmp;

    private Path dataFile;

    @BeforeEach
    void setup() throws IOException {
        dataFile = tmp.resolve("users.json");
        Files.createDirectories(dataFile.getParent());
        Files.writeString(dataFile, "[]");
    }

    private void seed(ObjectMapper mapper, User[] users) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(dataFile.toFile(), users);
    }

    @Test
    void load_readsExisting_assignsMissingIds_andAdvancesCounter() throws IOException {
        ObjectMapper real = new ObjectMapper();
        User[] users = {
                new User("user-5", "a", "a@x.com", "p", "HELPER"),
                new User("", "b", "b@x.com", "p", "ADMIN")
        };
        seed(real, users);

        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        assertEquals(2, dao.getUsers().length);

        // Existing legacy id is preserved
        assertNotNull(dao.getUser("user-5"));

        // The missing id was auto-assigned a numeric string (started at "1" during load)
        User assigned = null;
        for (User u : dao.getUsers()) if (!"user-5".equals(u.getId())) assigned = u;
        assertNotNull(assigned);
        assertTrue(assigned.getId().matches("\\d+"), "assigned id should be numeric like '1'");

        // Next generated id should be max(5,1)+1 = 6
        User created = dao.createUser(new User(null, "c", "c@x.com", "p", "HELPER"));
        assertEquals("6", created.getId());
    }

    @Test
    void constructor_throws_whenReadFails() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        Files.writeString(dataFile, "[1]"); // invalid shape for expected User[]
        when(mapper.readValue(any(InputStream.class), eq(User[].class))).thenThrow(new IOException("read"));
        assertThrows(IOException.class, () -> new UserApiFileDAO(dataFile.toString(), mapper));
    }

    @Test
    void load_missingOrEmpty_createsEmptyArray() throws IOException {
        ObjectMapper real = new ObjectMapper();
        Path fresh = tmp.resolve("fresh").resolve("users.json");

        UserApiFileDAO dao = new UserApiFileDAO(fresh.toString(), real);

        assertEquals(0, dao.getUsers().length);
        assertTrue(Files.exists(fresh));
        String content = Files.readString(fresh).trim();
        assertTrue(content.startsWith("[") && content.endsWith("]"));
    }

    @Test
    void getUsers_and_getUser() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new User[]{
                new User("user-1", "u1", "u1@x.com", "p", "HELPER"),
                new User("2", "u2", "u2@x.com", "p", "ADMIN") // numeric id is fine
        });

        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        assertEquals(2, dao.getUsers().length);
        assertEquals("u1", dao.getUser("user-1").getUsername());
        assertEquals("u2", dao.getUser("2").getUsername());
        assertNull(dao.getUser("nope"));
    }

    @Test
    void searchUsers_byUsernameAndEmail_andBlankReturnsAll() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new User[]{
                new User("1", "Alice", "a@example.com", "p", "HELPER"),
                new User("2", "bob", "bob@x.com", "p", "ADMIN"),
                new User("3", "carol", "c@Example.com", "p", "HELPER")
        });

        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        assertEquals(3, dao.searchUsers(null).length);
        assertEquals(3, dao.searchUsers(" ").length);
        assertEquals(1, dao.searchUsers("ali").length);
        assertEquals("Alice", dao.searchUsers("ali")[0].getUsername());
        assertEquals(3, dao.searchUsers("X").length); // matches bob@x.com and c@Example.com
    }

    @Test
    void createUser_success_persists_andPreservesProvidedUniqueId_orAssignsNew() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new User[]{}); // empty

        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        // Provided unique id is preserved (numeric string is valid)
        User withId = new User("77", "x", "x@x.com", "p", "HELPER");
        User created1 = dao.createUser(withId);
        assertEquals("77", created1.getId());
        assertNotNull(dao.getUser("77"));

        // Missing id -> assigned next numeric (starts at "1" since only "77" exists and generateId used only when needed)
        User created2 = dao.createUser(new User(null, "y", "y@x.com", "p", "ADMIN"));
        assertTrue(created2.getId().matches("\\d+"));
        assertNotNull(dao.getUser(created2.getId()));

        // Reload to ensure persistence
        UserApiFileDAO reloaded = new UserApiFileDAO(dataFile.toString(), real);
        assertNotNull(reloaded.getUser("77"));
        assertNotNull(reloaded.getUser(created2.getId()));
    }

    @Test
    void createUser_duplicateProvidedId_getsReassignedNewNumericId() throws IOException {
        ObjectMapper real = new ObjectMapper();
        // Seed with id "2"; nextNumericId will be set to max+1 = 3 on load
        seed(real, new User[]{ new User("2", "bob", "b@x.com", "p", "HELPER") });
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        // Try creating a user with same id "2" -> DAO should assign a fresh id ("3")
        User dup = new User("2", "new", "new@x.com", "p", "HELPER");
        User created = dao.createUser(dup);
        assertEquals("3", created.getId());
        assertNotNull(dao.getUser("3"));
    }

    @Test
    void createUser_saveIOException_bubblesAfterCtorSaveSucceeds() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);

        // Ensure file exists but is EMPTY so ctor will call save()
        Files.write(dataFile, new byte[0]);

        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        // 1st write (ctor save) succeeds, 2nd write (createUser) throws
        doNothing()
            .doThrow(new IOException("boom"))
            .when(writer).writeValue(any(OutputStream.class), any());

        // ctor: triggers first save()
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), mapper);

        // operation under test: triggers second save() -> throws
        assertThrows(IOException.class,
            () -> dao.createUser(new User(null, "x", "x@x.com", "p", "HELPER")));
    }

    @Test
    void updateUser_success_persists_andNormalizesRole() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new User[]{ new User("1", "alice", "a@x.com", "p", "HELPER") });
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        // Setting ADMIN should persist as "ADMIN"
        User u = new User("1", "Alice", "alice@x.com", "p2", "ADMIN");
        User out = dao.updateUser(u);
        assertNotNull(out);
        assertEquals("Alice", dao.getUser("1").getUsername());
        assertEquals("alice@x.com", dao.getUser("1").getEmail());
        assertEquals("ADMIN", dao.getUser("1").getRole());

        // Reload and verify
        UserApiFileDAO reloaded = new UserApiFileDAO(dataFile.toString(), real);
        assertEquals("Alice", reloaded.getUser("1").getUsername());

        // Non-admin role should normalize to "HELPER"
        User u2 = new User("1", "Alice", "alice@x.com", "p2", "RandomRole");
        assertEquals("HELPER", dao.updateUser(u2).getRole());
    }

    @Test
    void updateUser_nonexistent_returnsNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new User[]{});
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);
        assertNull(dao.updateUser(new User("9", "z", "z@x.com", "p", "HELPER")));
    }

    @Test
    void updateUser_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        User[] seed = { new User("1", "a", "a@x.com", "p", "HELPER") };
        when(mapper.readValue(any(InputStream.class), eq(User[].class))).thenReturn(seed);

        doNothing().when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("fail")).when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        assertThrows(IOException.class, () -> dao.updateUser(new User("1", "A", "a@x.com", "p", "HELPER")));
    }

    @Test
    void deleteUser_success_persists_and_deleteUser_notFound() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new User[]{
                new User("1", "a", "a@x.com", "p", "HELPER"),
                new User("2", "b", "b@x.com", "p", "ADMIN")
        });
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        assertTrue(dao.deleteUser("1"));
        assertNull(dao.getUser("1"));
        assertFalse(dao.deleteUser("1"));

        UserApiFileDAO reloaded = new UserApiFileDAO(dataFile.toString(), real);
        assertNull(reloaded.getUser("1"));
        assertNotNull(reloaded.getUser("2"));
    }

    @Test
    void deleteUser_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        User[] seed = { new User("1", "a", "a@x.com", "p", "HELPER") };
        when(mapper.readValue(any(InputStream.class), eq(User[].class))).thenReturn(seed);

        doNothing().when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("boom")).when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        assertThrows(IOException.class, () -> dao.deleteUser("1"));
    }

    @Test
    void shoppingCart_get_set_add_remove_persist() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new User[]{ new User("1", "a", "a@x.com", "p", "HELPER") });
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), real);

        assertNotNull(dao.getUserShoppingCart("1"));
        assertNull(dao.getUserShoppingCart("nope"));

        ShoppingCart cart = new ShoppingCart();
        cart.addItem(new Need("Router", 49, 1, 10, "hw"));
        dao.setUserShoppingCart("1", cart);
        assertEquals(1, dao.getUserShoppingCart("1").getItemsInShoppingCart().length);

        dao.addToUserShoppingCart("1", new Need("Cable", 5, 2, 10, "acc"));
        assertEquals(2, dao.getUserShoppingCart("1").getItemsInShoppingCart().length);

        dao.removeFromUserShoppingCart("1", new Need("Router", 49, 1, 10, "hw"));
        assertEquals(1, dao.getUserShoppingCart("1").getItemsInShoppingCart().length);

        UserApiFileDAO reloaded = new UserApiFileDAO(dataFile.toString(), real);
        assertEquals(1, reloaded.getUserShoppingCart("1").getItemsInShoppingCart().length);
        assertEquals("Cable", reloaded.getUserShoppingCart("1").getItemsInShoppingCart()[0].getName());
    }

    @Test
    void setCart_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        User[] seed = { new User("1", "a", "a@x.com", "p", "HELPER") };
        when(mapper.readValue(any(InputStream.class), eq(User[].class))).thenReturn(seed);

        doNothing().when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("fail")).when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        assertThrows(IOException.class, () -> dao.setUserShoppingCart("1", new ShoppingCart()));
    }

    @Test
    void addRemoveCartItems_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        User[] seed = { new User("1", "a", "a@x.com", "p", "HELPER") };
        when(mapper.readValue(any(InputStream.class), eq(User[].class))).thenReturn(seed);

        doNothing().when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        UserApiFileDAO dao = new UserApiFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("boom")).when(writer).writeValue(any(OutputStream.class), isA(User[].class));
        assertThrows(IOException.class, () -> dao.addToUserShoppingCart("1", new Need("X", 1, 1, 1, "t")));
    }
}
